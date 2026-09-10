package com.oleshchuk.teamties.integration.calendar

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CalendarRepositoryTest {

    private val now = Instant.parse("2026-06-16T09:00:00Z")
    private val repo = CalendarRepository(Clock.fixed(now, ZoneOffset.UTC))

    @Test
    fun `returns upcoming events sorted by start`() {
        val response = repo.getCalendar()
        assertEquals(3, response.events.size)
        val starts = response.events.map { it.start }
        assertEquals(starts.sorted(), starts)
        // all events are in the future relative to now
        assertTrue(response.events.all { Instant.parse(it.start).isAfter(now) })
    }

    @Test
    fun `availability is FREE when no event covers now`() {
        val events = listOf(
            CalendarEvent("1", "Later", now.plusSeconds(3600).toString(), now.plusSeconds(7200).toString()),
        )
        assertEquals(Availability.FREE, CalendarRepository.availabilityAt(now, events))
    }

    @Test
    fun `availability is BUSY when an event covers now`() {
        val events = listOf(
            CalendarEvent("1", "Ongoing", now.minusSeconds(600).toString(), now.plusSeconds(600).toString()),
        )
        assertEquals(Availability.BUSY, CalendarRepository.availabilityAt(now, events))
    }

    @Test
    fun `stub is FREE by default (all events in the future)`() {
        assertEquals(Availability.FREE, repo.getCalendar().availability)
    }
}
