package com.oleshchuk.teamties.feature.tasks.presentation.create

import com.oleshchuk.teamties.core.presentation.reducer.Reducer
import com.oleshchuk.teamties.core.essentials.coroutines.runCatchingCancellable
import com.oleshchuk.teamties.core.presentation.WithMviState
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.presentation.TasksRouter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class CreateTaskViewModel @Inject constructor(
    private val createTaskUseCase: CreateTaskUseCase,
    private val findSimilarTasksUseCase: FindSimilarTasksUseCase,
    private val parser: TaskDraftParser,
    private val router: TasksRouter,
) : AbstractViewModel(), WithMviState<CreateTaskViewModel.State> {

    private val reducer: Reducer<State> = createReducer(
        initialState = State(),
        nextState = { state, inProgress -> state.copy(isCreating = inProgress) },
    )
    val stateFlow: StateFlow<State> = reducer.stateFlow

    private val similarQuery = MutableStateFlow("")

    init {
        observeSimilarTasks()
    }

    fun onSummaryChange(value: String) {
        val draft = parser.parse(value, LocalDate.now())
        reducer.update {
            it.copy(
                summary = value,
                detected = draft.takeIf { parsed -> parsed.priority != null || parsed.dueDate != null },
                showSummaryError = false,
            )
        }
        similarQuery.value = draft.summary
    }

    fun onDescriptionChange(value: String) = reducer.update { it.copy(description = value) }

    fun onPriorityChange(value: TaskPriority?) = reducer.update {
        it.copy(manualPriority = value, priorityEdited = true)
    }

    fun onDueDateChange(value: LocalDate?) = reducer.update {
        it.copy(manualDueDate = value, dueDateEdited = true)
    }

    fun openTask(taskKey: String) = router.openTask(taskKey)

    fun openCreated() {
        val created = stateFlow.value.created ?: return
        router.showCreatedTask(created.task.key)
    }

    fun create() {
        val state = stateFlow.value
        if (state.isCreating) return
        val summary = parser.parse(state.summary, LocalDate.now()).summary
        if (summary.isBlank()) {
            reducer.update { it.copy(showSummaryError = true) }
            return
        }
        launch(hideProgressPolicy = WithMviState.HideProgressPolicy.OnError) {
            val creation = createTaskUseCase(
                NewTask(
                    summary = summary,
                    description = state.description.ifBlank { null },
                    priority = state.priority,
                    dueDate = state.dueDate,
                )
            )
            if (creation.warnings.isEmpty()) {
                router.showCreatedTask(creation.task.key)
            } else {
                reducer.update { it.copy(created = creation) }
            }
        }
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun observeSimilarTasks() {
        coroutineScope.launch {
            similarQuery
                .debounce(SimilarDebounceMillis)
                .distinctUntilChanged()
                .collectLatest { query ->
                    val similar = runCatchingCancellable { findSimilarTasksUseCase(query) }.getOrDefault(emptyList())
                    reducer.update { it.copy(similar = similar) }
                }
        }
    }

    data class State(
        val summary: String = "",
        val description: String = "",
        val manualPriority: TaskPriority? = null,
        val priorityEdited: Boolean = false,
        val manualDueDate: LocalDate? = null,
        val dueDateEdited: Boolean = false,
        val detected: TaskDraft? = null,
        val similar: List<Task> = emptyList(),
        val created: TaskCreation? = null,
        val isCreating: Boolean = false,
        val showSummaryError: Boolean = false,
    ) {
        val priority: TaskPriority? get() = if (priorityEdited) manualPriority else detected?.priority

        val dueDate: LocalDate? get() = if (dueDateEdited) manualDueDate else detected?.dueDate

        val hasDetectedValues: Boolean
            get() = (!priorityEdited && detected?.priority != null) || (!dueDateEdited && detected?.dueDate != null)
    }

    private companion object {
        const val SimilarDebounceMillis = 400L
    }

}
