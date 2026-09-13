package com.example

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.EventDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CountdownWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        updateAppWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for (appWidgetId in appWidgetIds) {
            editor.remove(PREF_PREFIX + appWidgetId)
        }
        editor.apply()
    }

    companion object {
        const val PREFS_NAME = "CountdownWidgetPrefs"
        const val PREF_PREFIX = "widget_event_id_"

        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val eventId = prefs.getInt(PREF_PREFIX + appWidgetId, -1)

            // Resolve actual size options
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)

            // Intentionally design sizes: Small (<=130), Large (>=250 width & >=110 height), Medium (default)
            val layoutId = when {
                minWidth >= 240 && minHeight >= 110 -> R.layout.countdown_widget_large
                minWidth <= 130 || minHeight <= 75 -> R.layout.countdown_widget_small
                else -> R.layout.countdown_widget_medium
            }

            val views = RemoteViews(context.packageName, layoutId)

            // Setup launch intent when widget is clicked
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("event_id", eventId) // Deep link to details
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Set pending intent on the background container to make the entire widget card clickable!
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            if (eventId == -1) {
                views.setTextViewText(R.id.widget_title, context.getString(R.string.widget_not_configured_title))
                views.setTextViewText(R.id.widget_time, context.getString(R.string.widget_not_configured_desc))
                if (layoutId == R.layout.countdown_widget_large) {
                    views.setTextViewText(R.id.widget_target_date, "")
                    views.setViewVisibility(R.id.widget_progress_bar, View.GONE)
                    views.setViewVisibility(R.id.widget_progress_label, View.GONE)
                }
                appWidgetManager.updateAppWidget(appWidgetId, views)
                return
            }

            // Load data asynchronously
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = EventDatabase.getDatabase(context)
                    val event = db.eventDao().getEventById(eventId)
                    if (event != null) {
                        views.setTextViewText(R.id.widget_title, event.name)
                        views.setTextViewText(R.id.widget_time, formatRemainingTime(event.targetTimeMillis))

                        if (layoutId == R.layout.countdown_widget_large) {
                            val sdf = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
                            views.setTextViewText(R.id.widget_target_date, "Target: " + sdf.format(Date(event.targetTimeMillis)))
                            views.setViewVisibility(R.id.widget_progress_bar, View.VISIBLE)
                            views.setViewVisibility(R.id.widget_progress_label, View.VISIBLE)

                            val total = event.targetTimeMillis - event.createdTimeMillis
                            val progressPercent = if (total <= 0) 100 else {
                                val elapsed = System.currentTimeMillis() - event.createdTimeMillis
                                ((elapsed.toDouble() / total) * 100).coerceIn(0.0, 100.0).toInt()
                            }
                            views.setProgressBar(R.id.widget_progress_bar, 100, progressPercent, false)
                            views.setTextViewText(R.id.widget_progress_label, "$progressPercent% elapsed")
                        }
                    } else {
                        views.setTextViewText(R.id.widget_title, "Event not found")
                        views.setTextViewText(R.id.widget_time, "Select a new event")
                        if (layoutId == R.layout.countdown_widget_large) {
                            views.setTextViewText(R.id.widget_target_date, "")
                            views.setViewVisibility(R.id.widget_progress_bar, View.GONE)
                            views.setViewVisibility(R.id.widget_progress_label, View.GONE)
                        }
                    }
                } catch (e: Exception) {
                    views.setTextViewText(R.id.widget_title, "Error loading")
                    views.setTextViewText(R.id.widget_time, e.localizedMessage ?: "Unknown error")
                }
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

        private fun formatRemainingTime(targetTime: Long): String {
            val currentTime = System.currentTimeMillis()
            val diff = targetTime - currentTime
            if (diff <= 0) {
                return "Event has arrived"
            }

            val totalSeconds = diff / 1000
            val days = totalSeconds / (24 * 3600)
            val hours = (totalSeconds % (24 * 3600)) / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60

            val parts = mutableListOf<String>()
            if (days > 0) {
                parts.add("${days}d")
            }
            if (hours > 0 || days > 0) {
                parts.add("${hours}h")
            }
            if (minutes > 0 || hours > 0 || days > 0) {
                parts.add("${minutes}m")
            }
            if (days == 0L && hours == 0L) {
                parts.add("${seconds}s")
            }

            return parts.joinToString(" ") + " remaining"
        }

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = android.content.ComponentName(context, CountdownWidget::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            if (appWidgetIds.isNotEmpty()) {
                val intent = Intent(context, CountdownWidget::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}
