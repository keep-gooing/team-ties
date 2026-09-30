package com.oleshchuk.teamties.glue.calendar

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.data.CalendarDataRepository
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import com.oleshchuk.teamties.feature.calendar.domain.repositories.CalendarRepository
import com.oleshchuk.teamties.glue.calendar.mappers.toDomainOverview
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import com.oleshchuk.teamties.glue.calendar.mappers.mapCalendarErrors

@Singleton
internal class CalendarRepositoryImpl @Inject constructor(
    private val dataRepository: CalendarDataRepository,
) : CalendarRepository {

    private val subject = ReloadableSource<CalendarOverview> {
        emit(mapCalendarErrors { dataRepository.getCalendar() }.toDomainOverview())
    }

    override fun getCalendar(): Flow<Container<CalendarOverview>> {
        return subject.listen()
    }

}
