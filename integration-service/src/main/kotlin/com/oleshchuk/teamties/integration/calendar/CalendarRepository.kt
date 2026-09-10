package com.oleshchuk.teamties.integration.calendar

import java.time.Clock
import java.time.Duration
import java.time.Instant

/**
 * Read-only calendar source.
 *
 * For this thesis a deterministic **stub** is used: it synthesises a few events
 * relative to "now" so the screen always shows upcoming items without external
 * credentials. This is the simplest reproducible option. To use a real source,
 * replace [upcomingEvents] with a Google Calendar API or CalDAV query (see
 * README); [availabilityAt] stays unchanged.
 */
class CalendarRepository(
    private val clock: Clock = Clock.systemUTC(),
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
        fun event(id: String, title: String, startOffset: Duration, length: Duration, location: String?) =
            CalendarEvent(
                id = id,
                title = title,
                start = now.plus(startOffset).toString(),
                end = now.plus(startOffset).plus(length).toString(),
                location = location,
            )
        return listOf(
            event("1", "Daily standup", Duration.ofHours(1), Duration.ofMinutes(15), "Room A / Matrix"),
            event("2", "Sprint review", Duration.ofDays(1), Duration.ofHours(1), "Zoom"),
            event("3", "1:1 with manager", Duration.ofDays(2), Duration.ofMinutes(30), null),
        ).sortedBy { it.start }
    }

    companion object {
        /**
         * Pure availability rule: BUSY if [now] falls within any event interval,
         * otherwise FREE.
         */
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
