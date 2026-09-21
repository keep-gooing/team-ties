package com.oleshchuk.teamties.feature.calendar.presentation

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.oleshchuk.teamties.feature.calendar.presentation.CalendarViewModel.State
import kotlinx.collections.immutable.ImmutableList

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
    Column(Modifier.fillMaxSize()) {
        AvailabilityBanner(availability = state.availability)
        if (state.events.isEmpty()) {
            Box(Modifier.fillMaxSize()) { EmptyCalendar() }
        } else {
            EventsList(events = state.events)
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
private fun EventsList(events: ImmutableList<CalendarEvent>) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(items = events, key = { it.id.value }) { event ->
            EventItem(event = event)
        }
    }
}

@Composable
private fun EventItem(event: CalendarEvent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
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
                text = formatTime(event.start),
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
            text = stringResource(R.string.calendar_empty_message),
            textAlign = TextAlign.Center,
        )
    }
}

/** Turns an ISO-8601 instant (e.g. `2026-06-16T10:00:00Z`) into `2026-06-16 10:00`. */
private fun formatTime(iso: String): String {
    val cleaned = iso.removeSuffix("Z")
    val parts = cleaned.split("T")
    if (parts.size != 2) return iso
    val date = parts[0]
    val time = parts[1].take(5)
    return "$date $time"
}
