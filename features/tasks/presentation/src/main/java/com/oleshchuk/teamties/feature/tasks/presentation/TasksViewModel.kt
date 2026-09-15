package com.oleshchuk.teamties.feature.tasks.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.containerMap
import com.oleshchuk.teamties.core.essentials.container.getOrNull
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.presentation.WithMviState
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetMyTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor(
    getMyTasksUseCase: GetMyTasksUseCase,
    private val changeTaskStatusUseCase: ChangeTaskStatusUseCase,
) : AbstractViewModel(),
    WithMviState<TasksViewModel.State> {

    private val reducer = getMyTasksUseCase.invoke()
        .containerMap { it.toImmutableList() }
        .toReducer(
            initialState = ::StateImpl,
            nextState = StateImpl::copy,
        )

    val stateFlow: StateFlow<Container<State>> = reducer.stateFlow

    fun executeAction(action: TasksAction) = when (action) {
        is TasksAction.ChangeStatus -> changeStatus(action.taskKey, action.targetStatus)
    }

    private fun changeStatus(taskKey: String, targetStatus: String) = launch {
        changeTaskStatusUseCase(taskKey, targetStatus)
    }

    interface State {
        val tasks: ImmutableList<Task>
    }

    private data class StateImpl(
        val originTasks: List<Task>,
    ) : State {
        override val tasks: ImmutableList<Task> = originTasks.toImmutableList()
    }

}
