package com.oleshchuk.teamties.feature.calendar.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

interface CalendarEvent {
    val id: Id
    val title: String
    val start: String
    val end: String
    val location: String?

    val meetingUrl: String?

    val room: String?

    val address: String?

    val organizer: String?

    val attendees: List<String>

    val description: String?

    val agenda: List<String>

    val preparation: List<String>

    data class Default(
        override val id: Id,
        override val title: String,
        override val start: String,
        override val end: String,
        override val location: String? = null,
        override val meetingUrl: String? = null,
        override val room: String? = null,
        override val address: String? = null,
        override val organizer: String? = null,
        override val attendees: List<String> = emptyList(),
        override val description: String? = null,
        override val agenda: List<String> = emptyList(),
        override val preparation: List<String> = emptyList(),
    ) : CalendarEvent
}

val CalendarEvent.hasDetails: Boolean
    get() = !meetingUrl.isNullOrBlank() || !room.isNullOrBlank() || !address.isNullOrBlank() ||
        !organizer.isNullOrBlank() || attendees.isNotEmpty() || !description.isNullOrBlank() ||
        agenda.isNotEmpty() || preparation.isNotEmpty()
