package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Event
import com.example.ui.components.CategoryHelper
import com.example.ui.components.calculateTimeRemaining
import com.example.ui.components.AestheticBackgroundContainer
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    event: Event?,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onPinClick: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    if (event == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    var ticker by remember { mutableStateOf(0) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000)
            ticker++
        }
    }

    val remaining = remember(event.targetTimeMillis, ticker) {
        calculateTimeRemaining(event.targetTimeMillis)
    }

    val targetDateStr = remember(event.targetTimeMillis) {
        val sdf = SimpleDateFormat("EEEE, MMMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        sdf.format(Date(event.targetTimeMillis))
    }

    val progress = remember(event.targetTimeMillis, event.createdTimeMillis, ticker) {
        val total = event.targetTimeMillis - event.createdTimeMillis
        if (total <= 0) 1.0f else {
            val elapsed = System.currentTimeMillis() - event.createdTimeMillis
            (elapsed.toDouble() / total).coerceIn(0.0, 1.0).toFloat()
        }
    }

    val categoryInfo = remember(event.category) {
        CategoryHelper.getCategoryByName(event.category)
    }

    // Adapt layout color design based on whether we are using an aesthetic wallpaper background
    val isSolid = event.backgroundType == "solid"
    val onSurfaceColor = if (isSolid) MaterialTheme.colorScheme.onSurface else Color.White
    val headlineColor = if (isSolid) MaterialTheme.colorScheme.onBackground else Color.White
    val cardBgColor = if (isSolid) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.12f)
    val dividerColor = if (isSolid) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.2f)

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = stringResource(id = R.string.delete_confirm_title), fontWeight = FontWeight.Bold) },
            text = { Text(text = stringResource(id = R.string.delete_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm()
                    },
                    modifier = Modifier.testTag("dialog_confirm_button")
                ) {
                    Text(text = stringResource(id = R.string.delete_button), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    modifier = Modifier.testTag("dialog_cancel_button")
                ) {
                    Text(text = stringResource(id = R.string.cancel_button))
                }
            },
            modifier = Modifier.testTag("delete_dialog")
        )
    }

    AestheticBackgroundContainer(
        backgroundType = event.backgroundType,
        backgroundValue = event.backgroundValue,
        modifier = Modifier.fillMaxSize(),
        blurBackground = true
    ) {
        Scaffold(
            modifier = modifier.testTag("detail_screen"),
            containerColor = Color.Transparent, // Let the aesthetic wallpaper flow seamlessly!
            topBar = {
                TopAppBar(
                    title = { Text(text = "Countdown Details", fontWeight = FontWeight.ExtraBold) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick, modifier = Modifier.testTag("back_button")) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        // Pin toggler
                        IconButton(onClick = { onPinClick(event) }, modifier = Modifier.testTag("detail_pin_button")) {
                            Icon(
                                imageVector = if (event.isPinned) Icons.Filled.Star else Icons.Outlined.Star,
                                contentDescription = "Pin event",
                                tint = if (event.isPinned) MaterialTheme.colorScheme.primary else onSurfaceColor.copy(alpha = 0.7f)
                            )
                        }
                        IconButton(onClick = onEditClick, modifier = Modifier.testTag("edit_button")) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit event", tint = onSurfaceColor.copy(alpha = 0.7f))
                        }
                        IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.testTag("delete_button")) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete event", tint = MaterialTheme.colorScheme.error)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = headlineColor
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // Category Tag
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Surface(
                        color = if (isSolid) MaterialTheme.colorScheme.primaryContainer else Color.White.copy(alpha = 0.2f),
                        contentColor = if (isSolid) MaterialTheme.colorScheme.onPrimaryContainer else Color.White,
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = categoryInfo.icon,
                                contentDescription = categoryInfo.name,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = categoryInfo.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (event.isPinned) {
                        Surface(
                            color = if (isSolid) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                            contentColor = if (isSolid) MaterialTheme.colorScheme.onSecondaryContainer else Color.White,
                            shape = RoundedCornerShape(100.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Pinned",
                                    modifier = Modifier.size(14.dp),
                                    tint = if (isSolid) MaterialTheme.colorScheme.primary else Color.White
                                )
                                Text(
                                    text = "Pinned Hero",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Event Title & Target Date Details
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = event.name,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1).sp
                        ),
                        textAlign = TextAlign.Center,
                        color = headlineColor,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Text(
                        text = "Targeting $targetDateStr",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceColor.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Countdown Area with luxurious translucent blocks
                if (remaining.hasArrived) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSolid) MaterialTheme.colorScheme.primaryContainer else Color.White.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.arrived).uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            color = if (isSolid) MaterialTheme.colorScheme.onPrimaryContainer else Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp)
                        )
                    }
                } else {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val useCompactColumn = maxWidth < 380.dp

                        if (useCompactColumn) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    CountdownUnitBlock(modifier = Modifier.weight(1f), value = remaining.days.toString(), label = "Days", cardColor = cardBgColor, textColor = onSurfaceColor)
                                    CountdownUnitBlock(modifier = Modifier.weight(1f), value = remaining.hours.toString(), label = "Hours", cardColor = cardBgColor, textColor = onSurfaceColor)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    CountdownUnitBlock(modifier = Modifier.weight(1f), value = remaining.minutes.toString(), label = "Minutes", cardColor = cardBgColor, textColor = onSurfaceColor)
                                    CountdownUnitBlock(modifier = Modifier.weight(1f), value = remaining.seconds.toString(), label = "Seconds", cardColor = cardBgColor, textColor = onSurfaceColor)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CountdownUnitBlock(modifier = Modifier.weight(1f), value = remaining.days.toString(), label = "Days", cardColor = cardBgColor, textColor = onSurfaceColor)
                                CountdownUnitBlock(modifier = Modifier.weight(1f), value = remaining.hours.toString(), label = "Hours", cardColor = cardBgColor, textColor = onSurfaceColor)
                                CountdownUnitBlock(modifier = Modifier.weight(1f), value = remaining.minutes.toString(), label = "Minutes", cardColor = cardBgColor, textColor = onSurfaceColor)
                                CountdownUnitBlock(modifier = Modifier.weight(1f), value = remaining.seconds.toString(), label = "Seconds", cardColor = cardBgColor, textColor = onSurfaceColor)
                            }
                        }
                    }
                }

                // Progress Bar tracking Milestone percentages
                if (!remaining.hasArrived && progress > 0f) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isSolid) MaterialTheme.colorScheme.primary else Color.White,
                            trackColor = if (isSolid) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.25f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Milestone elapsed",
                                style = MaterialTheme.typography.bodySmall,
                                color = onSurfaceColor.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = onSurfaceColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Notes Description Block (only shown if present)
                if (!event.notes.isNullOrBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Notes",
                                    tint = onSurfaceColor.copy(alpha = 0.8f),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Notes & Details",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = onSurfaceColor
                                )
                            }
                            HorizontalDivider(color = dividerColor)
                            Text(
                                text = event.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = onSurfaceColor.copy(alpha = 0.9f),
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CountdownUnitBlock(
    value: String,
    label: String,
    cardColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value.padStart(2, '0'),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                ),
                color = textColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                color = textColor.copy(alpha = 0.65f),
                textAlign = TextAlign.Center
            )
        }
    }
}
