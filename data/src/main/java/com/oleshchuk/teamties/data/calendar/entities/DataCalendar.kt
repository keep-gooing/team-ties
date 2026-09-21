package com.oleshchuk.teamties.data.calendar.entities

/** Data-layer representation of the calendar overview. */
data class DataCalendar(
    val availability: String,
    val events: List<DataCalendarEvent>,
)

data class DataCalendarEvent(
    val id: String,
    val title: String,
    val start: String,
    val end: String,
    val location: String?,
)
