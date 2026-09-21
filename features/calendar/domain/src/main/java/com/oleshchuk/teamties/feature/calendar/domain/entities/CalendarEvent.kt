package com.oleshchuk.teamties.feature.calendar.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

/**
 * A single calendar event. Times are ISO-8601 instant strings (as returned by
 * the integration service).
 */
interface CalendarEvent {
    val id: Id
    val title: String
    val start: String
    val end: String
    val location: String?

    data class Default(
        override val id: Id,
        override val title: String,
        override val start: String,
        override val end: String,
        override val location: String? = null,
    ) : CalendarEvent
}
