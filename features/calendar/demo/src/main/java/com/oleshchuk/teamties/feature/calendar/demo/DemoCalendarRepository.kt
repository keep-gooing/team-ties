package com.oleshchuk.teamties.feature.calendar.demo

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarEvent
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import com.oleshchuk.teamties.feature.calendar.domain.repositories.CalendarRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoCalendarRepository @Inject constructor() : CalendarRepository {

    private val subject = ReloadableSource<CalendarOverview> {
        delay(1000)
        emit(
            CalendarOverview(
                availability = Availability.FREE,
                events = listOf(
                    CalendarEvent.Default(Id("1"), "Daily standup", "2026-06-17T09:00:00Z", "2026-06-17T09:15:00Z", "Room A / Matrix"),
                    CalendarEvent.Default(Id("2"), "Sprint review", "2026-06-17T13:00:00Z", "2026-06-17T14:00:00Z", "Zoom"),
                    CalendarEvent.Default(Id("3"), "1:1 with manager", "2026-06-18T11:00:00Z", "2026-06-18T11:30:00Z", null),
                ),
            )
        )
    }

    override fun getCalendar(): Flow<Container<CalendarOverview>> {
        return subject.listen()
    }

}
