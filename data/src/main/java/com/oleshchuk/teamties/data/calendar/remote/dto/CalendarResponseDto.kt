package com.oleshchuk.teamties.data.calendar.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class CalendarResponseDto(
    val availability: String,
    val events: List<CalendarEventDto> = emptyList(),
)

@Serializable
internal data class CalendarEventDto(
    val id: String,
    val title: String,
    val start: String,
    val end: String,
    val location: String? = null,
)
