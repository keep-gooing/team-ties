package com.oleshchuk.teamties.glue.calendar

import com.oleshchuk.teamties.data.calendar.entities.DataCalendar
import com.oleshchuk.teamties.data.calendar.entities.DataCalendarEvent
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.glue.calendar.mappers.toDomainOverview
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarMapperTest {

    @Test
    fun `maps availability and events to domain`() {
        val data = DataCalendar(
            availability = "BUSY",
            events = listOf(
                DataCalendarEvent("1", "Standup", "2026-10-16T10:00:00Z", "2026-10-16T10:15:00Z", "Room A"),
            ),
        )

        val overview = data.toDomainOverview()

        assertEquals(Availability.BUSY, overview.availability)
        assertEquals(1, overview.events.size)
        assertEquals("1", overview.events[0].id.value)
        assertEquals("Standup", overview.events[0].title)
        assertEquals("Room A", overview.events[0].location)
    }

    @Test
    fun `unknown availability maps to UNKNOWN`() {
        val data = DataCalendar(availability = "weird", events = emptyList())
        assertEquals(Availability.UNKNOWN, data.toDomainOverview().availability)
    }
}
