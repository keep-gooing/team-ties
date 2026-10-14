package com.oleshchuk.teamties.integration.calendar

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

class CalendarRepository(
    private val clock: Clock = Clock.systemUTC(),
    private val zone: ZoneId = ZoneId.of("Europe/Kyiv"),
) {
    fun getCalendar(): CalendarResponse {
        val now = clock.instant()
        val events = upcomingEvents(now)
        return CalendarResponse(
            availability = availabilityAt(now, events),
            events = events,
        )
    }

    private fun upcomingEvents(now: Instant): List<CalendarEvent> {
        val today = now.atZone(zone).toLocalDate()

        fun at(dayOffset: Long, hour: Int, minute: Int, length: Duration): Pair<String, String> {
            val start = today.plusDays(dayOffset).atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant()
            return start.toString() to start.plus(length).toString()
        }

        val (standupStart, standupEnd) = at(0, 10, 0, Duration.ofMinutes(15))
        val (reviewStart, reviewEnd) = at(1, 11, 0, Duration.ofHours(1))
        val (oneOnOneStart, oneOnOneEnd) = at(2, 10, 30, Duration.ofMinutes(30))
        val (workshopStart, workshopEnd) = at(3, 11, 0, Duration.ofHours(2))

        return listOf(
            CalendarEvent(
                id = "1",
                title = "Daily standup",
                start = standupStart,
                end = standupEnd,
                location = "Room A / Matrix",
                room = "Room A (6 seats), 4th floor",
                address = "12 Peremohy Ave, Kyiv",
                organizer = "Erik Eriksson",
                attendees = listOf("Alice Anderson", "Bob Brown", "Carol Clarke"),
                description = "Yesterday / today / blockers. 15 minutes, standing.",
            ),
            CalendarEvent(
                id = "2",
                title = "Sprint review",
                start = reviewStart,
                end = reviewEnd,
                location = "Zoom",
                meetingUrl = "https://zoom.example.com/j/8421337",
                organizer = "Carol Clarke",
                attendees = listOf("Alice Anderson", "Bob Brown", "David Davis", "Fiona Fischer"),
                description = "Demo of the sprint scope, then a look at the backlog.",
            ),
            CalendarEvent(
                id = "3",
                title = "1:1 with manager",
                start = oneOnOneStart,
                end = oneOnOneEnd,
                organizer = "Erik Eriksson",
                attendees = listOf("Alice Anderson"),
            ),
            CalendarEvent(
                id = "4",
                title = "Design review: directory screen",
                start = workshopStart,
                end = workshopEnd,
                location = "Room B / Figma",
                room = "Room B (12 seats), 5th floor",
                address = "12 Peremohy Ave, Kyiv",
                meetingUrl = "https://meet.example.com/design-review",
                organizer = "David Davis",
                attendees = listOf("Alice Anderson", "Carol Clarke"),
                description = "Walk through the employee card layout and the avatar states.",
            ),
            event("5", "Team lunch", at(0, 13, 0, Duration.ofHours(1)), "Cafe Verde", organizer = "Fiona Fischer", attendees = listOf("Alice Anderson", "Bob Brown", "Erik Eriksson")),
            event("6", "Backend sync", at(0, 16, 0, Duration.ofMinutes(45)), "Google Meet", meetingUrl = "https://meet.example.com/backend-sync", organizer = "Bob Brown", attendees = listOf("Alice Anderson", "David Davis"), description = "Matrix gateway rollout and API changes."),
            event("7", "Product planning", at(1, 14, 0, Duration.ofHours(1).plusMinutes(30)), "Room C", room = "Room C (8 seats), 3rd floor", address = "12 Peremohy Ave, Kyiv", organizer = "Carol Clarke", attendees = listOf("Alice Anderson", "Erik Eriksson", "Fiona Fischer"), description = "Priorities for the next quarter."),
            event("8", "Interview: Android developer", at(2, 14, 0, Duration.ofHours(1)), "Zoom", meetingUrl = "https://zoom.example.com/j/5530921", organizer = "Erik Eriksson", attendees = listOf("Alice Anderson", "David Davis")),
            event("9", "Retrospective", at(2, 17, 0, Duration.ofHours(1)), "Room A / Miro", room = "Room A (6 seats), 4th floor", address = "12 Peremohy Ave, Kyiv", meetingUrl = "https://miro.example.com/retro", organizer = "Carol Clarke", attendees = listOf("Alice Anderson", "Bob Brown", "Fiona Fischer"), description = "What went well, what to improve."),
            event("10", "Security training", at(3, 15, 0, Duration.ofHours(1)), "Teams", meetingUrl = "https://teams.example.com/l/security", organizer = "Fiona Fischer", attendees = listOf("Alice Anderson", "Bob Brown", "Carol Clarke", "David Davis", "Erik Eriksson")),
            event("11", "Daily standup", at(4, 10, 0, Duration.ofMinutes(15)), "Room A / Matrix", room = "Room A (6 seats), 4th floor", address = "12 Peremohy Ave, Kyiv", organizer = "Erik Eriksson", attendees = listOf("Alice Anderson", "Bob Brown", "Carol Clarke")),
            event("12", "Customer call: Acme", at(4, 13, 0, Duration.ofHours(1)), "Zoom", meetingUrl = "https://zoom.example.com/j/7712004", organizer = "David Davis", attendees = listOf("Alice Anderson", "Carol Clarke"), description = "Walkthrough of the integration roadmap."),
            event("13", "Release planning", at(5, 11, 0, Duration.ofHours(1)), "Room B", room = "Room B (12 seats), 5th floor", address = "12 Peremohy Ave, Kyiv", organizer = "Carol Clarke", attendees = listOf("Alice Anderson", "Bob Brown", "David Davis")),
        )
            .filter { Instant.parse(it.end).isAfter(now) }
            .sortedBy { Instant.parse(it.start) }
    }

    private fun event(
        id: String,
        title: String,
        times: Pair<String, String>,
        location: String? = null,
        meetingUrl: String? = null,
        room: String? = null,
        address: String? = null,
        organizer: String? = null,
        attendees: List<String> = emptyList(),
        description: String? = null,
    ) = CalendarEvent(id, title, times.first, times.second, location, meetingUrl, room, address, organizer, attendees, description)

    companion object {
        fun availabilityAt(now: Instant, events: List<CalendarEvent>): Availability {
            val busy = events.any { event ->
                val start = Instant.parse(event.start)
                val end = Instant.parse(event.end)
                !now.isBefore(start) && now.isBefore(end)
            }
            return if (busy) Availability.BUSY else Availability.FREE
        }
    }
}
