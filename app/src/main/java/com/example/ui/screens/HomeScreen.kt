package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Event
import com.example.ui.components.CategoryHelper
import com.example.ui.components.calculateTimeRemaining
import com.example.ui.components.AestheticBackgroundContainer
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    events: List<Event>,
    onAddClick: () -> Unit,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    var ticker by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000)
            ticker++
        }
    }

    // Sorting state
    val sortOptions = listOf("Soonest first", "Latest first", "Alphabetical")
    var selectedSortOption by remember { mutableStateOf("Soonest first") }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    // Toggle completed expansion
    var completedExpanded by remember { mutableStateOf(false) }

    // Partition events into Active and Completed
    val now = System.currentTimeMillis()
    val (activeEvents, completedEvents) = remember(events, ticker) {
        events.partition { it.targetTimeMillis > now }
    }

    // Pick active pinned event
    val pinnedEvent = remember(activeEvents) {
        activeEvents.find { it.isPinned }
    }

    // Apply sorting to active events (excluding the pinned one, which always goes to top)
    val sortedActiveEvents = remember(activeEvents, pinnedEvent, selectedSortOption) {
        val nonPinned = if (pinnedEvent != null) activeEvents.filter { it.id != pinnedEvent.id } else activeEvents
        when (selectedSortOption) {
            "Soonest first" -> nonPinned.sortedBy { it.targetTimeMillis }
            "Latest first" -> nonPinned.sortedByDescending { it.targetTimeMillis }
            "Alphabetical" -> nonPinned.sortedBy { it.name.lowercase() }
            else -> nonPinned
        }
    }

    Scaffold(
        modifier = modifier.testTag("home_screen"),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                letterSpacing = (-1).sp
                            )
                        )
                        Text(
                            text = "Cherish every precious moment",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                actions = {
                    // Sorting Button & Dropdown
                    Box(modifier = Modifier.wrapContentSize()) {
                        IconButton(
                            onClick = { sortMenuExpanded = true },
                            modifier = Modifier.testTag("sort_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Sort countdowns"
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            sortOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        selectedSortOption = option
                                        sortMenuExpanded = false
                                    },
                                    leadingIcon = {
                                        if (selectedSortOption == option) {
                                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    },
                                    modifier = Modifier.testTag("sort_item_${option.replace(" ", "_").lowercase()}")
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            LargeFloatingActionButton(
                onClick = onAddClick,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.testTag("add_button"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Countdown",
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    ) { innerPadding ->
        if (events.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("empty_state"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(32.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Empty list",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = stringResource(id = R.string.empty_events),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Build countdowns for birthdays, trips, and milestones to display them on your home screen.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("event_column"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // SECTION 1: PINNED HERO CENTERPIECE
                if (pinnedEvent != null) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Pinned",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(id = R.string.pinned_section_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            PinnedWidgetHeroCard(
                                event = pinnedEvent,
                                ticker = ticker,
                                onClick = { onEventClick(pinnedEvent) }
                            )
                        }
                    }
                }

                // SECTION 2: ACTIVE TIMERS LIST
                if (sortedActiveEvents.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (pinnedEvent != null) stringResource(id = R.string.all_active_section_title) else "Countdowns",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(100.dp)
                            ) {
                                Text(
                                    text = selectedSortOption,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    items(sortedActiveEvents, key = { it.id }) { event ->
                        RegularEventCard(
                            event = event,
                            ticker = ticker,
                            onClick = { onEventClick(event) }
                        )
                    }
                }

                // SECTION 3: COMPLETED COUNTDOWNS (Collapsible Header)
                if (completedEvents.isNotEmpty()) {
                    item {
                        Surface(
                            onClick = { completedExpanded = !completedExpanded },
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("completed_header")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Completed icon",
                                        tint = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = "${stringResource(id = R.string.completed_section_title)} (${completedEvents.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Icon(
                                    imageVector = if (completedExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Expand toggle",
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    if (completedExpanded) {
                        items(completedEvents, key = { it.id }) { event ->
                            RegularEventCard(
                                event = event,
                                ticker = ticker,
                                isEndedView = true,
                                onClick = { onEventClick(event) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PinnedWidgetHeroCard(
    event: Event,
    ticker: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remaining = remember(event.targetTimeMillis, ticker) {
        calculateTimeRemaining(event.targetTimeMillis)
    }

    val categoryInfo = remember(event.category) {
        CategoryHelper.getCategoryByName(event.category)
    }

    val targetDateStr = remember(event.targetTimeMillis) {
        val sdf = SimpleDateFormat("EE, MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        sdf.format(Date(event.targetTimeMillis))
    }

    val progress = remember(event.targetTimeMillis, event.createdTimeMillis, ticker) {
        val total = event.targetTimeMillis - event.createdTimeMillis
        if (total <= 0) 1.0f else {
            val elapsed = System.currentTimeMillis() - event.createdTimeMillis
            (elapsed.toDouble() / total).coerceIn(0.0, 1.0).toFloat()
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("event_card_${event.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        AestheticBackgroundContainer(
            backgroundType = event.backgroundType,
            backgroundValue = event.backgroundValue,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header (Category indicator & star mark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = categoryInfo.icon,
                                contentDescription = categoryInfo.name,
                                modifier = Modifier.size(14.dp),
                                tint = Color.White
                            )
                            Text(
                                text = categoryInfo.name.uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Pinned centerpiece",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Title & Details block
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = event.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Targeting $targetDateStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Massive Premium Typographical Display
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (remaining.hasArrived) {
                        Text(
                            text = stringResource(id = R.string.arrived),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val vStyle = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = (-1.5).sp
                            )
                            val lStyle = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold
                            )

                            if (remaining.days > 0) {
                                Text(text = "${remaining.days}", style = vStyle)
                                Text(text = "d", style = lStyle, modifier = Modifier.padding(bottom = 6.dp, end = 8.dp))
                            }
                            if (remaining.hours > 0 || remaining.days > 0) {
                                Text(text = "${remaining.hours}", style = vStyle)
                                Text(text = "h", style = lStyle, modifier = Modifier.padding(bottom = 6.dp, end = 8.dp))
                            }
                            if (remaining.minutes > 0 || remaining.hours > 0 || remaining.days > 0) {
                                Text(text = "${remaining.minutes}", style = vStyle)
                                Text(text = "m", style = lStyle, modifier = Modifier.padding(bottom = 6.dp, end = 8.dp))
                            }
                            Text(text = "${remaining.seconds}", style = vStyle)
                            Text(text = "s", style = lStyle, modifier = Modifier.padding(bottom = 6.dp))
                        }
                    }
                }

                // Elegant slider progress bar (M3 styled overlay)
                if (!remaining.hasArrived && progress > 0f) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Milestone Progress",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(0.7f)
                            )
                            Text(
                                text = "${(progress * 100).toInt()}% elapsed",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RegularEventCard(
    event: Event,
    ticker: Int,
    isEndedView: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remaining = remember(event.targetTimeMillis, ticker) {
        calculateTimeRemaining(event.targetTimeMillis)
    }

    val categoryInfo = remember(event.category) {
        CategoryHelper.getCategoryByName(event.category)
    }

    val targetDateStr = remember(event.targetTimeMillis) {
        val sdf = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        sdf.format(Date(event.targetTimeMillis))
    }

    val progress = remember(event.targetTimeMillis, event.createdTimeMillis, ticker) {
        val total = event.targetTimeMillis - event.createdTimeMillis
        if (total <= 0) 1.0f else {
            val elapsed = System.currentTimeMillis() - event.createdTimeMillis
            (elapsed.toDouble() / total).coerceIn(0.0, 1.0).toFloat()
        }
    }

    val isVisualActive = !isEndedView && !remaining.hasArrived

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("event_card_${event.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isEndedView || remaining.hasArrived) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isVisualActive && event.backgroundType == "solid") 1.dp else 0.dp),
        border = if (isEndedView || remaining.hasArrived) {
            null
        } else {
            CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            )
        }
    ) {
        AestheticBackgroundContainer(
            backgroundType = if (isEndedView || remaining.hasArrived) "solid" else event.backgroundType,
            backgroundValue = event.backgroundValue,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (event.backgroundType != "solid" && isVisualActive) Color.White.copy(0.2f) else MaterialTheme.colorScheme.secondaryContainer.copy(0.7f),
                            shape = RoundedCornerShape(100.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = categoryInfo.icon,
                                    contentDescription = categoryInfo.name,
                                    modifier = Modifier.size(12.dp),
                                    tint = if (event.backgroundType != "solid" && isVisualActive) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = categoryInfo.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (event.backgroundType != "solid" && isVisualActive) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        // Star indicating pins
                        if (event.isPinned) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Pinned",
                                tint = if (event.backgroundType != "solid" && isVisualActive) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Event details block
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = event.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isVisualActive && event.backgroundType != "solid") {
                                Color.White
                            } else if (isEndedView || remaining.hasArrived) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isEndedView || remaining.hasArrived) "Happened on $targetDateStr" else "Target: $targetDateStr",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isVisualActive && event.backgroundType != "solid") Color.White.copy(0.7f) else MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Remaining countdown numbers
                    if (isEndedView || remaining.hasArrived) {
                        Text(
                            text = stringResource(id = R.string.arrived),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            val vStyle = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = if (event.backgroundType != "solid") Color.White else MaterialTheme.colorScheme.primary
                            )
                            val lStyle = MaterialTheme.typography.labelSmall.copy(
                                color = if (event.backgroundType != "solid") Color.White.copy(0.7f) else MaterialTheme.colorScheme.outline,
                                fontWeight = FontWeight.Bold
                            )

                            if (remaining.days > 0) {
                                Text(text = "${remaining.days}", style = vStyle)
                                Text(text = "d", style = lStyle, modifier = Modifier.padding(bottom = 2.dp, end = 4.dp))
                            }
                            if (remaining.hours > 0 || remaining.days > 0) {
                                Text(text = "${remaining.hours}", style = vStyle)
                                Text(text = "h", style = lStyle, modifier = Modifier.padding(bottom = 2.dp, end = 4.dp))
                            }
                            if (remaining.minutes > 0 || remaining.hours > 0 || remaining.days > 0) {
                                Text(text = "${remaining.minutes}", style = vStyle)
                                Text(text = "m", style = lStyle, modifier = Modifier.padding(bottom = 2.dp, end = 4.dp))
                            }
                            Text(text = "${remaining.seconds}", style = vStyle)
                            Text(text = "s", style = lStyle, modifier = Modifier.padding(bottom = 2.dp))
                        }
                    }
                }

                // Progress Indicator at the base
                if (isVisualActive && progress > 0f) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        color = if (event.backgroundType != "solid") Color.White else MaterialTheme.colorScheme.primary,
                        trackColor = if (event.backgroundType != "solid") Color.White.copy(0.2f) else Color.Transparent
                    )
                }
            }
        }
    }
}
