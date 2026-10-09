package com.oleshchuk.teamties.feature.calendar.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.sp
import com.oleshchuk.teamties.core.theme.material.BrandGradient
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
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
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
    val dayEvents = eventsByDate[selectedDate].orEmpty()
    Column(Modifier.fillMaxSize()) {
        AvailabilityBanner(availability = state.availability)
        DaysStrip(
            days = days,
            today = today,
            selected = selectedDate,
            datesWithEvents = eventsByDate.keys,
            onSelect = { selectedDate = it },
        )
        DayHeader(date = selectedDate, today = today, eventsCount = dayEvents.size)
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

private val ScreenPadding = 20.dp
private val DayChipShape = RoundedCornerShape(20.dp)
private val EventCardShape = RoundedCornerShape(22.dp)

@Composable
private fun DaysStrip(
    days: List<LocalDate>,
    today: LocalDate,
    selected: LocalDate,
    datesWithEvents: Set<LocalDate>,
    onSelect: (LocalDate) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = Dimens.TinyPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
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
    val colors = MaterialTheme.colorScheme
    val contentColor = when {
        isSelected -> colors.onPrimary
        isToday -> colors.primary
        else -> colors.onSurface
    }
    val background = if (isSelected) {
        Modifier
            .shadow(elevation = 10.dp, shape = DayChipShape, spotColor = colors.primary, ambientColor = colors.primary)
            .background(BrandGradient, DayChipShape)
    } else {
        Modifier
            .background(colors.surfaceContainerLowest, DayChipShape)
            .border(
                width = if (isToday) 1.5.dp else 1.dp,
                color = if (isToday) colors.primary else colors.outlineVariant,
                shape = DayChipShape,
            )
    }
    Column(
        modifier = Modifier
            .then(background)
            .clip(DayChipShape)
            .clickable(onClick = onClick)
            .width(58.dp)
            .padding(top = 12.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                .replaceFirstChar { it.titlecase(Locale.getDefault()) },
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) contentColor.copy(alpha = 0.85f) else colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = contentColor,
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .background(
                    color = when {
                        !hasEvents -> Color.Transparent
                        isSelected -> colors.onPrimary
                        else -> colors.primary
                    },
                    shape = CircleShape,
                )
        )
    }
}

@Composable
private fun AvailabilityBanner(availability: Availability) {
    val (label, color) = when (availability) {
        Availability.FREE -> stringResource(R.string.calendar_available) to MaterialTheme.colorScheme.secondary
        Availability.BUSY -> stringResource(R.string.calendar_busy) to MaterialTheme.colorScheme.error
        Availability.UNKNOWN -> stringResource(R.string.calendar_availability_unknown) to MaterialTheme.colorScheme.outline
    }
    Row(
        modifier = Modifier
            .padding(start = ScreenPadding, end = ScreenPadding, top = Dimens.MediumPadding, bottom = Dimens.MediumPadding)
            .background(color.copy(alpha = 0.12f), CircleShape)
            .padding(start = 10.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(color.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = color,
        )
    }
}

@Composable
private fun DayHeader(date: LocalDate, today: LocalDate, eventsCount: Int) {
    val relative = when (date) {
        today -> stringResource(R.string.calendar_today)
        today.plusDays(1) -> stringResource(R.string.calendar_tomorrow)
        else -> null
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 28.dp, bottom = Dimens.MediumPadding),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f)) {
            if (relative != null) {
                Text(
                    text = relative.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = formatDayTitle(date),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (eventsCount > 0) {
            Text(
                text = pluralStringResource(R.plurals.calendar_events_count, eventsCount, eventsCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(start = Dimens.SmallPadding)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }
}

@Composable
private fun EventsList(events: List<CalendarEvent>) {
    var openedEvent: CalendarEvent? by remember { mutableStateOf(null) }
    openedEvent?.let { event ->
        EventDetailsDialog(event = event, onDismiss = { openedEvent = null })
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(items = events, key = { _, event -> event.id.value }) { index, event ->
            EventItem(event = event, accent = eventAccent(index), onClick = { openedEvent = event })
        }
    }
}

@Composable
private fun eventAccent(index: Int): Color {
    val colors = MaterialTheme.colorScheme
    return when (index % 3) {
        0 -> colors.primary
        1 -> colors.secondary
        else -> colors.tertiary
    }
}

@Composable
private fun EventItem(event: CalendarEvent, accent: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = EventCardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .padding(Dimens.MediumPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.width(52.dp)) {
                Text(
                    text = formatTime(event.start),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = formatTime(event.end),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(Dimens.SmallSpace))
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent, CircleShape)
            )
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = event.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = when {
                            event.location == null -> Icons.Default.LocationOff
                            event.meetingUrl != null -> Icons.Default.Videocam
                            else -> Icons.Default.LocationOn
                        },
                        contentDescription = null,
                        tint = if (event.location == null) MaterialTheme.colorScheme.outline else accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = event.location ?: stringResource(R.string.calendar_no_location),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = Dimens.ExtraSmallPadding),
            )
        }
    }
}

@Composable
private fun BoxScope.EmptyCalendar() {
    Column(
        modifier = Modifier
            .padding(Dimens.LargePadding)
            .align(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Event,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary,
                contentDescription = null,
            )
        }
        Text(
            text = stringResource(R.string.calendar_empty_day_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private val TimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DayTitleFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM")
private val DateTimeFormatterFull = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private fun parseLocal(iso: String): ZonedDateTime? =
    runCatching { Instant.parse(iso).atZone(ZoneId.systemDefault()) }.getOrNull()

private fun CalendarEvent.localDate(): LocalDate =
    parseLocal(start)?.toLocalDate() ?: LocalDate.MIN

private fun formatTime(iso: String): String =
    parseLocal(iso)?.format(TimeFormatter) ?: iso

private fun formatDateTime(iso: String): String =
    parseLocal(iso)?.format(DateTimeFormatterFull) ?: iso

private fun formatDayTitle(date: LocalDate): String =
    date.format(DayTitleFormatter.withLocale(Locale.getDefault()))
        .replaceFirstChar { it.titlecase(Locale.getDefault()) }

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
                val uriHandler = LocalUriHandler.current
                DetailRow(
                    icon = Icons.Default.Videocam,
                    labelRes = R.string.calendar_detail_link,
                    value = event.meetingUrl,
                    onClick = event.meetingUrl?.let { url -> { runCatching { uriHandler.openUri(url) } } },
                )
                DetailRow(Icons.Default.MeetingRoom, R.string.calendar_detail_room, event.room)
                DetailRow(Icons.Default.LocationOn, R.string.calendar_detail_address, event.address)
                DetailRow(Icons.Default.Person, R.string.calendar_detail_organizer, event.organizer)
                DetailRow(
                    icon = Icons.Default.Group,
                    labelRes = R.string.calendar_detail_attendees,
                    value = event.attendees.takeIf { it.isNotEmpty() }?.joinToString(", "),
                )
                DetailRow(Icons.Default.Notes, R.string.calendar_detail_notes, event.description)
                AgendaRow(event.agenda)
                PreparationRow(event.preparation)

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
    onClick: (() -> Unit)? = null,
) {
    if (value.isNullOrBlank()) return
    DetailSection(icon = icon, labelRes = labelRes) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (onClick != null) MaterialTheme.colorScheme.primary else Color.Unspecified,
            textDecoration = if (onClick != null) TextDecoration.Underline else null,
            modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
        )
    }
}

@Composable
private fun AgendaRow(items: List<String>) {
    if (items.isEmpty()) return
    DetailSection(icon = Icons.Default.FormatListNumbered, labelRes = R.string.calendar_detail_agenda) {
        items.forEachIndexed { index, item ->
            Text(text = "${index + 1}. $item", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun PreparationRow(items: List<String>) {
    if (items.isEmpty()) return
    val checked = remember(items) { mutableStateListOf(*Array(items.size) { false }) }
    DetailSection(icon = Icons.Default.Checklist, labelRes = R.string.calendar_detail_preparation) {
        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = checked[index],
                        role = Role.Checkbox,
                        onValueChange = { checked[index] = it },
                    )
                    .padding(vertical = Dimens.TinyPadding),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                    Checkbox(
                        checked = checked[index],
                        onCheckedChange = null,
                    )
                }
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = if (checked[index]) TextDecoration.LineThrough else null,
                    color = if (checked[index]) MaterialTheme.colorScheme.outline else Color.Unspecified,
                )
            }
        }
    }
}

@Composable
private fun DetailSection(
    icon: ImageVector,
    labelRes: Int,
    content: @Composable () -> Unit,
) {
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
            content()
        }
    }
}
