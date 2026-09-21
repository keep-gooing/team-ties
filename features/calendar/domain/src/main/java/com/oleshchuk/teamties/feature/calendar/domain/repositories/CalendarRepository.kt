package com.oleshchuk.teamties.feature.calendar.domain.repositories

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import kotlinx.coroutines.flow.Flow

interface CalendarRepository {

    /**
     * Observe the user's calendar overview (availability + upcoming events).
     * The flow is reloadable (supports pull-to-refresh).
     */
    fun getCalendar(): Flow<Container<CalendarOverview>>

}
