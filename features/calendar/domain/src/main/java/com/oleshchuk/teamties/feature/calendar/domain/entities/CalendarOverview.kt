package com.oleshchuk.teamties.feature.calendar.domain.entities

data class CalendarOverview(
    val availability: Availability,
    val events: List<CalendarEvent>,
)
