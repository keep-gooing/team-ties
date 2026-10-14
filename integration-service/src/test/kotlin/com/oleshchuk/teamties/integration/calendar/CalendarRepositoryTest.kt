package com.oleshchuk.teamties.integration.calendar

import java.time.Clock
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalendarRepositoryTest {

    private val kyiv = ZoneId.of("Europe/Kyiv")
    private val now = kyivTime(9, 0)
    private val repo = repoAt(now)

    private fun kyivTime(hour: Int, minute: Int): Instant =
        LocalDateTime.of(2026, 6, 16, hour, minute).atZone(kyiv).toInstant()

    private fun repoAt(instant: Instant) = CalendarRepository(Clock.fixed(instant, kyiv), kyiv)

    @Test
    fun `returns upcoming events sorted by start`() {
        val response = repo.getCalendar()
        assertEquals(13, response.events.size)
        val starts = response.events.map { it.start }
        assertEquals(starts.sorted(), starts)
        assertTrue(response.events.all { Instant.parse(it.start).isAfter(now) })
    }

    @Test
    fun `carries the joining details that apply to each event`() {
        val events = repo.getCalendar().events.associateBy { it.title }

        val videoCall = events.getValue("Sprint review")
        assertEquals("https://zoom.example.com/j/8421337", videoCall.meetingUrl)
        assertNull(videoCall.room)

        val onSite = events.getValue("Daily standup")
        assertEquals("Room A (6 seats), 4th floor", onSite.room)
        assertEquals("12 Peremohy Ave, Kyiv", onSite.address)
        assertNull(onSite.meetingUrl)

        val oneOnOne = events.getValue("1:1 with manager")
        assertNull(oneOnOne.meetingUrl)
        assertNull(oneOnOne.room)
        assertEquals(listOf("Alice Anderson"), oneOnOne.attendees)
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
    fun `stub is BUSY during the daily standup`() {
        val response = repoAt(kyivTime(10, 5)).getCalendar()
        assertEquals(Availability.BUSY, response.availability)
        assertEquals("1", response.events.first().id)
    }

    @Test
    fun `stub is FREE between meetings`() {
        val response = repoAt(kyivTime(11, 0)).getCalendar()
        assertEquals(Availability.FREE, response.availability)
        assertTrue(response.events.none { it.id == "1" })
    }
}
