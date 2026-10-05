package com.oleshchuk.teamties.integration.calendar

import kotlinx.serialization.Serializable

enum class Availability { FREE, BUSY }

@Serializable
data class CalendarEvent(
    val id: String,
    val title: String,
    val start: String,
    val end: String,
    val location: String? = null,
    val meetingUrl: String? = null,
    val room: String? = null,
    val address: String? = null,
    val organizer: String? = null,
    val attendees: List<String> = emptyList(),
    val description: String? = null,
)

@Serializable
data class CalendarResponse(
    val availability: Availability,
    val events: List<CalendarEvent>,
)
