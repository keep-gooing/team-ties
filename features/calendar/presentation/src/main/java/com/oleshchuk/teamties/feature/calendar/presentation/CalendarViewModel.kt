package com.oleshchuk.teamties.feature.calendar.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.presentation.WithMviState
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.calendar.domain.GetCalendarUseCase
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarEvent
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    getCalendarUseCase: GetCalendarUseCase,
) : AbstractViewModel(),
    WithMviState<CalendarViewModel.State> {

    private val reducer = getCalendarUseCase.invoke()
        .toReducer(
            initialState = ::StateImpl,
            nextState = StateImpl::copy,
        )

    val stateFlow: StateFlow<Container<State>> = reducer.stateFlow

    interface State {
        val availability: Availability
        val events: ImmutableList<CalendarEvent>
    }

    private data class StateImpl(
        val overview: CalendarOverview,
    ) : State {
        override val availability: Availability = overview.availability
        override val events: ImmutableList<CalendarEvent> = overview.events.toImmutableList()
    }

}
