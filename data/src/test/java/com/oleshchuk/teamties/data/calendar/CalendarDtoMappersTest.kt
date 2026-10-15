package com.oleshchuk.teamties.data.calendar

import com.oleshchuk.teamties.data.calendar.remote.dto.CalendarEventDto
import com.oleshchuk.teamties.data.calendar.remote.dto.CalendarResponseDto
import com.oleshchuk.teamties.data.calendar.remote.toDataCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalendarDtoMappersTest {

    @Test
    fun `maps response with events`() {
        val dto = CalendarResponseDto(
            availability = "BUSY",
            events = listOf(
                CalendarEventDto("1", "Standup", "2026-10-16T10:00:00Z", "2026-10-16T10:15:00Z", "Room A"),
                CalendarEventDto("2", "Review", "2026-10-17T10:00:00Z", "2026-10-17T11:00:00Z", null),
            ),
        )

        val data = dto.toDataCalendar()

        assertEquals("BUSY", data.availability)
        assertEquals(2, data.events.size)
        assertEquals("Standup", data.events[0].title)
        assertEquals("Room A", data.events[0].location)
        assertNull(data.events[1].location)
    }

    @Test
    fun `maps empty events`() {
        val data = CalendarResponseDto(availability = "FREE").toDataCalendar()
        assertEquals("FREE", data.availability)
        assertEquals(0, data.events.size)
    }
}
