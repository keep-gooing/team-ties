package com.oleshchuk.teamties.feature.tasks.presentation.details

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.Reload
import com.oleshchuk.teamties.core.essentials.container.getOrNull
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.coroutines.containerCatching
import com.oleshchuk.teamties.core.presentation.WithCommonDependencies
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.tasks.domain.AddTaskCommentUseCase
import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetTaskDetailsUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskTransition
import com.oleshchuk.teamties.feature.tasks.presentation.TasksRouter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskDetailsViewModel @Inject constructor(
    private val getTaskDetailsUseCase: GetTaskDetailsUseCase,
    private val changeTaskStatusUseCase: ChangeTaskStatusUseCase,
    private val addTaskCommentUseCase: AddTaskCommentUseCase,
    private val router: TasksRouter,
) : AbstractViewModel(), WithCommonDependencies {

    private val _stateFlow = MutableStateFlow<Container<TaskDetails>>(pendingContainer())
    val stateFlow: StateFlow<Container<TaskDetails>> = _stateFlow

    private val _uiFlow = MutableStateFlow(UiState())
    val uiFlow: StateFlow<UiState> = _uiFlow

    private var taskKey: String? = null

    private val reloadFunction: Reload = { silently -> reload(silently) }

    fun load(key: String) {
        if (taskKey == key) return
        taskKey = key
        reload()
    }

    fun reload(silently: Boolean = false) {
        val key = taskKey ?: return
        coroutineScope.launch {
            val current = _stateFlow.value.getOrNull()
            _stateFlow.value = if (silently && current != null) {
                successContainer(current, isLoadingInBackground = true, reload = reloadFunction)
            } else {
                pendingContainer()
            }
            _stateFlow.value = fetch(key)
        }
    }

    fun transition(transition: TaskTransition) {
        val key = taskKey ?: return
        if (_uiFlow.value.pendingTransitionId != null) return
        coroutineScope.launch {
            _uiFlow.update { it.copy(pendingTransitionId = transition.id) }
            try {
                changeTaskStatusUseCase(key, transition.targetStatus.name)
                _stateFlow.value = fetch(key)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                exceptionHandler.handleException(e)
                logger.e(e)
            } finally {
                _uiFlow.update { it.copy(pendingTransitionId = null) }
            }
        }
    }

    fun onCommentDraftChange(value: String) = _uiFlow.update { it.copy(commentDraft = value) }

    fun sendComment() {
        val key = taskKey ?: return
        val ui = _uiFlow.value
        if (ui.isSendingComment || ui.commentDraft.isBlank()) return
        coroutineScope.launch {
            _uiFlow.update { it.copy(isSendingComment = true) }
            try {
                val comment = addTaskCommentUseCase(key, ui.commentDraft) ?: return@launch
                _stateFlow.value.getOrNull()?.let { details ->
                    _stateFlow.value = successContainer(
                        details.copy(comments = details.comments + comment),
                        reload = reloadFunction,
                    )
                }
                _uiFlow.update { it.copy(commentDraft = "") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                exceptionHandler.handleException(e)
                logger.e(e)
            } finally {
                _uiFlow.update { it.copy(isSendingComment = false) }
            }
        }
    }

    fun openChat() {
        val details = _stateFlow.value.getOrNull() ?: return
        val chatId = details.chatId ?: return
        router.openChat(chatId, details.task.key)
    }

    private suspend fun fetch(key: String): Container<TaskDetails> {
        return containerCatching(reloadFunction) { getTaskDetailsUseCase(key) }
    }

    data class UiState(
        val commentDraft: String = "",
        val isSendingComment: Boolean = false,
        val pendingTransitionId: String? = null,
    )

}
