package com.oleshchuk.teamties.feature.calendar.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarEventTest {

    private val bare = CalendarEvent.Default(Id("1"), "Lunch", "2026-12-05T12:00:00Z", "2026-12-05T13:00:00Z")

    @Test
    fun `event with only time and location has no details`() {
        assertFalse(bare.copy(location = "Canteen").hasDetails)
    }

    @Test
    fun `blank strings and empty lists do not count as details`() {
        assertFalse(bare.copy(meetingUrl = " ", room = "", organizer = " ", description = "").hasDetails)
    }

    @Test
    fun `any single detail is enough`() {
        listOf(
            bare.copy(meetingUrl = "https://meet.example/x"),
            bare.copy(room = "4.12"),
            bare.copy(address = "Kyiv"),
            bare.copy(organizer = "Olha"),
            bare.copy(attendees = listOf("Bohdan")),
            bare.copy(description = "Quarterly"),
            bare.copy(agenda = listOf("Intro")),
            bare.copy(preparation = listOf("Read the doc")),
        ).forEach { assertTrue(it.toString(), it.hasDetails) }
    }
}
