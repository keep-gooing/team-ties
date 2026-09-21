package com.oleshchuk.teamties.feature.calendar.domain.entities

/** Current availability plus the list of upcoming events. */
data class CalendarOverview(
    val availability: Availability,
    val events: List<CalendarEvent>,
)
