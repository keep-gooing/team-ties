package com.oleshchuk.teamties.feature.directory.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.containerMap
import com.oleshchuk.teamties.core.presentation.WithMviState
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.directory.domain.GetDirectoryUseCase
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class DirectoryViewModel @Inject constructor(
    getDirectoryUseCase: GetDirectoryUseCase,
    private val router: DirectoryRouter,
) : AbstractViewModel(),
    WithMviState<DirectoryViewModel.State> {

    private val reducer = getDirectoryUseCase.invoke()
        .containerMap { it.toImmutableList() }
        .toReducer(
            initialState = ::StateImpl,
            nextState = StateImpl::copy,
        )

    val stateFlow: StateFlow<Container<State>> = reducer.stateFlow

    fun executeAction(action: DirectoryAction) = when (action) {
        is DirectoryAction.Search -> reducer.updateState { it.copy(query = action.query) }
        is DirectoryAction.OpenEmployee -> router.openEmployee(action.employeeId)
    }

    interface State {
        val query: String
        val employees: ImmutableList<Employee>
    }

    private data class StateImpl(
        val all: List<Employee>,
        override val query: String = "",
    ) : State {
        override val employees: ImmutableList<Employee> = all
            .filter { it.matches(query) }
            .toImmutableList()
    }

    companion object {
        private fun Employee.matches(query: String): Boolean {
            if (query.isBlank()) return true
            val q = query.trim()
            return name.contains(q, ignoreCase = true) ||
                department.contains(q, ignoreCase = true)
        }
    }
}
