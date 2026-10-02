package com.oleshchuk.teamties.feature.calendar.demo

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarEvent
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import com.oleshchuk.teamties.feature.calendar.domain.repositories.CalendarRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoCalendarRepository @Inject constructor() : CalendarRepository {

    private val subject = ReloadableSource<CalendarOverview> {
        delay(1000)
        val today = LocalDate.now(ZoneOffset.UTC)
        fun meeting(
            id: String,
            title: String,
            dayOffset: Long,
            startTime: String,
            minutes: Long,
            location: String?,
        ): CalendarEvent {
            val start = LocalDateTime.of(today.plusDays(dayOffset), LocalTime.parse(startTime))
            return CalendarEvent.Default(
                id = Id(id),
                title = title,
                start = start.toInstant(ZoneOffset.UTC).toString(),
                end = start.plusMinutes(minutes).toInstant(ZoneOffset.UTC).toString(),
                location = location,
            )
        }
        emit(
            CalendarOverview(
                availability = Availability.FREE,
                events = listOf(
                    meeting("1", "Daily standup", 0, "09:00", 15, "Room A / Matrix"),
                    meeting("2", "Sprint review", 0, "13:00", 60, "Zoom"),
                    meeting("3", "1:1 with manager", 0, "16:00", 30, null),
                    meeting("4", "Product planning", 1, "10:30", 90, "Room C"),
                    meeting("5", "Design review", 1, "15:00", 60, "Figma"),
                    meeting("6", "Interview: Android developer", 2, "11:00", 60, "Zoom"),
                    meeting("7", "Retrospective", 2, "14:00", 60, "Room A / Miro"),
                    meeting("8", "Security training", 3, "12:00", 60, "Teams"),
                    meeting("9", "Daily standup", 4, "09:00", 15, "Room A / Matrix"),
                    meeting("10", "Customer call: Acme", 4, "13:00", 60, "Zoom"),
                    meeting("11", "Release planning", 5, "11:00", 60, "Room B"),
                ),
            )
        )
    }

    override fun getCalendar(): Flow<Container<CalendarOverview>> {
        return subject.listen()
    }

}
