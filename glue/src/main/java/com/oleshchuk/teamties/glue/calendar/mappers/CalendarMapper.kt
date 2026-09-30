package com.oleshchuk.teamties.glue.calendar.mappers

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.calendar.entities.DataCalendar
import com.oleshchuk.teamties.data.calendar.entities.DataCalendarEvent
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarEvent
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview

fun DataCalendar.toDomainOverview(): CalendarOverview = CalendarOverview(
    availability = availability.toAvailability(),
    events = events.map { it.toDomainEvent() },
)

internal fun DataCalendarEvent.toDomainEvent(): CalendarEvent = CalendarEvent.Default(
    id = Id(id),
    title = title,
    start = start,
    end = end,
    location = location,
    meetingUrl = meetingUrl,
    room = room,
    address = address,
    organizer = organizer,
    attendees = attendees,
    description = description,
)

internal fun String.toAvailability(): Availability =
    when (uppercase()) {
        "FREE" -> Availability.FREE
        "BUSY" -> Availability.BUSY
        else -> Availability.UNKNOWN
    }
