package com.oleshchuk.teamties.feature.calendar.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarEvent
import com.oleshchuk.teamties.feature.calendar.domain.entities.hasDetails
import com.oleshchuk.teamties.feature.calendar.presentation.CalendarViewModel.State

fun ScreenScope.calendarScreen() {
    val viewModel: CalendarViewModel = viewModel()
    toolbar {
        titleRes = R.string.calendar_title
    }
    content {
        val container: Container<State> by viewModel.stateFlow.collectAsState()
        ContainerView(
            modifier = Modifier.fillMaxSize(),
            enablePullToRefresh = true,
            container = container,
        ) { state ->
            CalendarContent(state = state)
        }
    }
}

@Composable
internal fun BoxScope.CalendarContent(state: State) {
    val today = remember { LocalDate.now() }
    val eventsByDate = remember(state.events) {
        state.events.groupBy { it.localDate() }
    }
    val days = remember(eventsByDate, today) {
        val lastDay = maxOf(today.plusDays(DEFAULT_DAYS - 1), eventsByDate.keys.maxOrNull() ?: today)
        generateSequence(today) { it.plusDays(1) }
            .takeWhile { !it.isAfter(lastDay) }
            .toList()
    }
    var selectedDate by rememberSaveable(stateSaver = DateSaver) { mutableStateOf(today) }
    Column(Modifier.fillMaxSize()) {
        AvailabilityBanner(availability = state.availability)
        DaysStrip(
            days = days,
            today = today,
            selected = selectedDate,
            datesWithEvents = eventsByDate.keys,
            onSelect = { selectedDate = it },
        )
        Text(
            text = formatDayTitle(selectedDate, today),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = Dimens.MediumPadding,
                vertical = Dimens.ExtraSmallPadding,
            ),
        )
        val dayEvents = eventsByDate[selectedDate].orEmpty()
        if (dayEvents.isEmpty()) {
            Box(Modifier.fillMaxSize()) { EmptyCalendar() }
        } else {
            EventsList(events = dayEvents)
        }
    }
}

private val DateSaver = Saver<LocalDate, String>(
    save = { it.toString() },
    restore = { LocalDate.parse(it) },
)

private const val DEFAULT_DAYS = 7L

@Composable
private fun DaysStrip(
    days: List<LocalDate>,
    today: LocalDate,
    selected: LocalDate,
    datesWithEvents: Set<LocalDate>,
    onSelect: (LocalDate) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = Dimens.SmallPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
    ) {
        items(items = days, key = { it.toEpochDay() }) { date ->
            DayChip(
                date = date,
                isToday = date == today,
                isSelected = date == selected,
                hasEvents = date in datesWithEvents,
                onClick = { onSelect(date) },
            )
        }
    }
}

@Composable
private fun DayChip(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    hasEvents: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Dimens.SmallPadding),
        color = containerColor,
        contentColor = contentColor,
        border = if (isToday && !isSelected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
    ) {
        Column(
            modifier = Modifier
                .width(52.dp)
                .padding(vertical = Dimens.ExtraSmallPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace),
        ) {
            Text(
                text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        color = if (hasEvents) contentColor else Color.Transparent,
                        shape = CircleShape,
                    )
            )
        }
    }
}

@Composable
private fun AvailabilityBanner(availability: Availability) {
    val (label, color) = when (availability) {
        Availability.FREE -> stringResource(R.string.calendar_available) to MaterialTheme.colorScheme.primary
        Availability.BUSY -> stringResource(R.string.calendar_busy) to MaterialTheme.colorScheme.error
        Availability.UNKNOWN -> stringResource(R.string.calendar_availability_unknown) to MaterialTheme.colorScheme.outline
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimens.SmallPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.SmallPadding)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}

@Composable
private fun EventsList(events: List<CalendarEvent>) {
    var openedEvent: CalendarEvent? by remember { mutableStateOf(null) }
    openedEvent?.let { event ->
        EventDetailsDialog(event = event, onDismiss = { openedEvent = null })
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(items = events, key = { it.id.value }) { event ->
            EventItem(event = event, onClick = { openedEvent = event })
        }
    }
}

@Composable
private fun EventItem(event: CalendarEvent, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.SmallPadding, vertical = Dimens.ExtraSmallPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(Dimens.SmallPadding),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ) {
            Text(
                text = "${formatTime(event.start)} – ${formatTime(event.end)}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(
                    horizontal = Dimens.SmallPadding,
                    vertical = Dimens.TinyPadding,
                ),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace)) {
            Text(
                text = event.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = event.location ?: stringResource(R.string.calendar_no_location),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Composable
private fun BoxScope.EmptyCalendar() {
    Column(
        modifier = Modifier
            .padding(Dimens.MediumPadding)
            .align(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Default.Event,
            modifier = Modifier.size(Dimens.MediumImageSize),
            tint = MaterialTheme.colorScheme.outline,
            contentDescription = null,
        )
        Text(
            text = stringResource(R.string.calendar_empty_day_message),
            textAlign = TextAlign.Center,
        )
    }
}

private val TimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DateTimeFormatterFull = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private fun parseLocal(iso: String): ZonedDateTime? =
    runCatching { Instant.parse(iso).atZone(ZoneId.systemDefault()) }.getOrNull()

private fun CalendarEvent.localDate(): LocalDate =
    parseLocal(start)?.toLocalDate() ?: LocalDate.MIN

private fun formatTime(iso: String): String =
    parseLocal(iso)?.format(TimeFormatter) ?: iso

private fun formatDateTime(iso: String): String =
    parseLocal(iso)?.format(DateTimeFormatterFull) ?: iso

private fun formatDayTitle(date: LocalDate, today: LocalDate): String {
    val formatted = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL))
    return when (date) {
        today -> "Today, $formatted"
        today.plusDays(1) -> "Tomorrow, $formatted"
        else -> formatted
    }
}

@Composable
private fun EventDetailsDialog(
    event: CalendarEvent,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(event.title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
            ) {
                DetailRow(
                    icon = Icons.Default.Schedule,
                    labelRes = R.string.calendar_detail_time,
                    value = "${formatDateTime(event.start)} – ${formatTime(event.end)}",
                )
                DetailRow(Icons.Default.Videocam, R.string.calendar_detail_link, event.meetingUrl)
                DetailRow(Icons.Default.MeetingRoom, R.string.calendar_detail_room, event.room)
                DetailRow(Icons.Default.LocationOn, R.string.calendar_detail_address, event.address)
                DetailRow(Icons.Default.Person, R.string.calendar_detail_organizer, event.organizer)
                DetailRow(
                    icon = Icons.Default.Group,
                    labelRes = R.string.calendar_detail_attendees,
                    value = event.attendees.takeIf { it.isNotEmpty() }?.joinToString(", "),
                )
                DetailRow(Icons.Default.Notes, R.string.calendar_detail_notes, event.description)

                if (!event.hasDetails) {
                    Text(
                        text = stringResource(R.string.calendar_detail_none),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.calendar_detail_close))
            }
        },
    )
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    labelRes: Int,
    value: String?,
) {
    if (value.isNullOrBlank()) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(Dimens.MediumIconSize),
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline,
            )
            Text(text = value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
