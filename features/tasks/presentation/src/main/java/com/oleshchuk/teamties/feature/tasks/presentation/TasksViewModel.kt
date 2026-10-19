package com.oleshchuk.teamties.feature.tasks.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.getOrNull
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.coroutines.runCatchingCancellable
import com.oleshchuk.teamties.core.presentation.WithMviState
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetMyTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetTaskDetailsUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor(
    getMyTasksUseCase: GetMyTasksUseCase,
    private val getTaskDetailsUseCase: GetTaskDetailsUseCase,
    private val changeTaskStatusUseCase: ChangeTaskStatusUseCase,
    private val router: TasksRouter,
) : AbstractViewModel(),
    WithMviState<TasksViewModel.State> {

    private val uiFlow = MutableStateFlow(UiState())

    private val reducer = combineToReducer(
        getMyTasksUseCase.invoke(),
        uiFlow.map(::successContainer),
        initialState = ::buildState,
        nextState = { _, tasks, ui -> buildState(tasks, ui) },
    )

    val stateFlow: StateFlow<Container<State>> = reducer.stateFlow

    fun executeAction(action: TasksAction) = when (action) {
        is TasksAction.ChangeStatus -> changeStatus(action.taskKey, action.targetStatus)
        is TasksAction.LoadStatusOptions -> loadStatusOptions(action.taskKey)
        is TasksAction.AdvanceStatus -> advanceStatus(action.taskKey)
        is TasksAction.SelectFilter -> uiFlow.update { it.copy(filter = action.filter) }
        is TasksAction.OpenTask -> router.openTask(action.taskKey)
        TasksAction.CreateTask -> router.launchCreateTask()
    }

    private fun advanceStatus(taskKey: String) {
        val task = currentTasks().firstOrNull { it.key == taskKey } ?: return
        val next = task.status.nextStatusName ?: return
        changeStatus(taskKey, next)
    }

    private fun loadStatusOptions(taskKey: String) {
        if (taskKey in uiFlow.value.statusOptions) return
        val task = currentTasks().firstOrNull { it.key == taskKey } ?: return
        launch {
            val targets = runCatchingCancellable { getTaskDetailsUseCase(taskKey).transitions }
                .getOrDefault(emptyList())
                .map { it.targetStatus.name }
                .filterNot { it.equals(task.status.name, ignoreCase = true) }
                .distinctBy { it.lowercase() }
                .ifEmpty { fallbackStatusOptions(task.status) }
            uiFlow.update { it.copy(statusOptions = it.statusOptions + (taskKey to targets)) }
        }
    }

    private fun changeStatus(taskKey: String, targetStatus: String) {
        if (taskKey in uiFlow.value.pendingKeys) return
        uiFlow.update { it.copy(pendingKeys = it.pendingKeys + taskKey, statusOptions = it.statusOptions - taskKey) }
        launch {
            try {
                changeTaskStatusUseCase(taskKey, targetStatus)
            } finally {
                uiFlow.update { it.copy(pendingKeys = it.pendingKeys - taskKey) }
            }
        }
    }

    private fun currentTasks(): List<Task> {
        return (stateFlow.value.getOrNull() as? StateImpl)?.allTasks.orEmpty()
    }

    private fun buildState(tasks: List<Task>, ui: UiState): State {
        val today = LocalDate.now()
        return StateImpl(
            allTasks = tasks,
            tasks = tasks.filter(ui.filter::matches).sortedWith(focusOrder(today)).toImmutableList(),
            filter = ui.filter,
            counts = TaskFilter.entries.associateWith { filter -> tasks.count(filter::matches) }.toImmutableMap(),
            pendingKeys = ui.pendingKeys.toImmutableSet(),
            statusOptions = ui.statusOptions.mapValues { it.value.toImmutableList() }.toImmutableMap(),
            today = today,
        )
    }

    interface State {
        val tasks: ImmutableList<Task>
        val filter: TaskFilter get() = TaskFilter.ALL
        val counts: ImmutableMap<TaskFilter, Int> get() = persistentMapOf()
        val pendingKeys: ImmutableSet<String> get() = persistentSetOf()
        val statusOptions: ImmutableMap<String, ImmutableList<String>> get() = persistentMapOf()
        val today: LocalDate get() = LocalDate.now()
    }

    private data class UiState(
        val filter: TaskFilter = TaskFilter.ALL,
        val pendingKeys: Set<String> = emptySet(),
        val statusOptions: Map<String, List<String>> = emptyMap(),
    )

    private data class StateImpl(
        val allTasks: List<Task>,
        override val tasks: ImmutableList<Task>,
        override val filter: TaskFilter,
        override val counts: ImmutableMap<TaskFilter, Int>,
        override val pendingKeys: ImmutableSet<String>,
        override val statusOptions: ImmutableMap<String, ImmutableList<String>>,
        override val today: LocalDate,
    ) : State

    companion object {
        private val DefaultStatuses = listOf(TaskStatus.TO_DO, TaskStatus.IN_PROGRESS, TaskStatus.DONE)

        fun fallbackStatusOptions(current: TaskStatus): List<String> =
            DefaultStatuses.filter { TaskStatus(it).category != current.category }

        fun focusOrder(today: LocalDate): Comparator<Task> =
            compareBy<Task> { it.status.category == TaskStatus.Category.DONE }
                .thenBy { it.dueDate == null }
                .thenBy { it.dueDate ?: today }
    }

}
