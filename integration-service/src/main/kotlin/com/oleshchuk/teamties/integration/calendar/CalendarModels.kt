package com.oleshchuk.teamties.integration.calendar

import kotlinx.serialization.Serializable

/** Free/busy availability of the user right now. */
enum class Availability { FREE, BUSY }

/** A single calendar event. Times are ISO-8601 instants (UTC). */
@Serializable
data class CalendarEvent(
    val id: String,
    val title: String,
    val start: String,
    val end: String,
    val location: String? = null,
)

/** Response of `GET /api/calendar`: current availability + upcoming events. */
@Serializable
data class CalendarResponse(
    val availability: Availability,
    val events: List<CalendarEvent>,
)
