package com.oleshchuk.teamties.data.calendar.remote

import com.oleshchuk.teamties.data.calendar.entities.DataCalendar
import com.oleshchuk.teamties.data.calendar.entities.DataCalendarEvent
import com.oleshchuk.teamties.data.calendar.remote.dto.CalendarEventDto
import com.oleshchuk.teamties.data.calendar.remote.dto.CalendarResponseDto

internal fun CalendarResponseDto.toDataCalendar(): DataCalendar = DataCalendar(
    availability = availability,
    events = events.map { it.toDataEvent() },
)

internal fun CalendarEventDto.toDataEvent(): DataCalendarEvent = DataCalendarEvent(
    id = id,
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
