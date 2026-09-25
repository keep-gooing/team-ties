package com.oleshchuk.teamties.data.calendar.entities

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
    val meetingUrl: String? = null,
    val room: String? = null,
    val address: String? = null,
    val organizer: String? = null,
    val attendees: List<String> = emptyList(),
    val description: String? = null,
)
