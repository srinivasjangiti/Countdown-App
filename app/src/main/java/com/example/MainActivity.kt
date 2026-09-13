package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.screens.CreateEventScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CountdownViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: CountdownViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val events by viewModel.allEvents.collectAsState()

                // Check for widget deep link event ID
                val widgetEventId = remember {
                    val id = intent?.getIntExtra("event_id", -1) ?: -1
                    if (id != -1) id else null
                }

                LaunchedEffect(widgetEventId) {
                    widgetEventId?.let { id ->
                        navController.navigate("detail/$id") {
                            // Avoid adding duplicate destinations
                            launchSingleTop = true
                        }
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // 1. Home Screen
                        composable("home") {
                            HomeScreen(
                                events = events,
                                onAddClick = {
                                    navController.navigate("create")
                                },
                                onEventClick = { event ->
                                    navController.navigate("detail/${event.id}")
                                }
                            )
                        }

                        // 2. Detail Screen
                        composable(
                            route = "detail/{eventId}",
                            arguments = listOf(navArgument("eventId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val eventId = backStackEntry.arguments?.getInt("eventId") ?: -1
                            val eventState by viewModel.getEventById(eventId).collectAsState(initial = null)

                            DetailScreen(
                                event = eventState,
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onEditClick = {
                                    navController.navigate("create?eventId=$eventId")
                                },
                                onDeleteConfirm = {
                                    viewModel.deleteEventById(eventId)
                                    navController.popBackStack()
                                },
                                onPinClick = { event ->
                                    viewModel.togglePinEvent(event)
                                }
                            )
                        }

                        // 3. Create/Edit Event Screen
                        composable(
                            route = "create?eventId={eventId}",
                            arguments = listOf(navArgument("eventId") {
                                type = NavType.StringType // Optional query arguments are easier to handle as strings
                                nullable = true
                                defaultValue = null
                            })
                        ) { backStackEntry ->
                            val eventIdStr = backStackEntry.arguments?.getString("eventId")
                            val eventId = eventIdStr?.toIntOrNull() ?: -1
                            
                            val editEvent by remember(eventId) {
                                if (eventId != -1) {
                                    viewModel.getEventById(eventId)
                                } else {
                                    kotlinx.coroutines.flow.flowOf(null)
                                }
                            }.collectAsState(initial = null)

                            CreateEventScreen(
                                initialEvent = editEvent,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onSaveClick = { name, targetTimeMillis, notes, category, isPinned, bgType, bgValue ->
                                    if (eventId == -1) {
                                        viewModel.insertEvent(name, targetTimeMillis, notes, category, isPinned, bgType, bgValue)
                                    } else {
                                        val createdTime = editEvent?.createdTimeMillis ?: System.currentTimeMillis()
                                        viewModel.updateEvent(eventId, name, targetTimeMillis, notes, category, isPinned, createdTime, bgType, bgValue)
                                    }
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
