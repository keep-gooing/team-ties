package com.oleshchuk.teamties.feature.calendar.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.feature.calendar.domain.GetCalendarUseCase
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import com.oleshchuk.teamties.feature.calendar.domain.repositories.CalendarRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class GetCalendarUseCaseImpl @Inject constructor(
    private val repository: CalendarRepository,
) : GetCalendarUseCase {

    override fun invoke(): Flow<Container<CalendarOverview>> {
        return repository.getCalendar()
    }

}
