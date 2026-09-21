package com.oleshchuk.teamties.feature.calendar.domain

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import kotlinx.coroutines.flow.Flow

interface GetCalendarUseCase {

    /**
     * Observe the user's calendar overview.
     */
    operator fun invoke(): Flow<Container<CalendarOverview>>

}
