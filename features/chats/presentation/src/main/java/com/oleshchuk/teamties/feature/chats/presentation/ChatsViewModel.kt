package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.containerMap
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.coroutines.runCatchingCancellable
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.WithMviState
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.chats.domain.DeleteChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.RefreshChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.entities.hasUnreadMessages
import com.oleshchuk.teamties.feature.chats.presentation.effects.ChatsUserChoices
import com.oleshchuk.teamties.feature.chats.presentation.tasks.TaskCreationEvent
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ChatsViewModel @Inject constructor(
    getChatsUseCase: GetChatsUseCase,
    private val deleteChatUseCase: DeleteChatUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val findSimilarTasksUseCase: FindSimilarTasksUseCase,
    private val taskDraftParser: TaskDraftParser,
    private val refreshChatsUseCase: RefreshChatsUseCase,
    private val router: ChatsRouter,
    private val userChoices: ChatsUserChoices,
) : AbstractViewModel(),
    WithMviState<ChatsViewModel.State> {

    private val reducer = getChatsUseCase.invoke()
        .containerMap { it.toImmutableList() }
        .toReducer(
            initialState = ::StateImpl,
            nextState = StateImpl::copy,
        )

    val stateFlow: StateFlow<Container<State>> = reducer.stateFlow

    private val _taskEvents = MutableSharedFlow<TaskCreationEvent>(extraBufferCapacity = 4)
    val taskEvents: SharedFlow<TaskCreationEvent> = _taskEvents

    private var isCreatingTask = false

    fun executeAction(action: ChatsAction) = when (action) {
        is ChatsAction.DeleteChat -> deleteChat(action.chat)
        is ChatsAction.OpenChat -> router.openChat(action.chatId.value, action.title)
        is ChatsAction.CreateChat -> router.launchDirectory()
        is ChatsAction.OpenTasks -> router.launchTasks()
        is ChatsAction.OpenDirectory -> router.launchDirectory()
        is ChatsAction.OpenCalendar -> router.launchCalendar()
        is ChatsAction.OpenSearch -> router.launchSearch()
        is ChatsAction.CreateTask -> createTask(action.chatId, action.draft)
        is ChatsAction.ToggleUnreadFilter -> toggleUnreadFilter()
    }

    fun refresh() = launch {
        runCatchingCancellable { refreshChatsUseCase() }
            .onFailure { logger.d("Failed to refresh chats: ${it.message}") }
    }

    suspend fun findSimilarTasks(summary: String): List<Task> = findSimilarTasksUseCase(summary)

    fun draftFromChat(chat: Chat): TaskDraft = parseTaskDraft(chat.lastMessage ?: chat.title)

    fun parseTaskDraft(text: String): TaskDraft = taskDraftParser.parse(text, LocalDate.now())

    private fun createTask(chatId: Id, draft: TaskDraft) {
        if (draft.summary.isBlank() || isCreatingTask) return
        isCreatingTask = true
        launch {
            try {
                _taskEvents.emit(TaskCreationEvent.Created(createTaskUseCase(draft.toNewTask(chatId))))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _taskEvents.emit(TaskCreationEvent.Failed)
            } finally {
                isCreatingTask = false
            }
        }
    }

    private fun deleteChat(chat: Chat) = launch {
        if (!userChoices.confirmChatRemoval(chat)) return@launch
        val chatId = chat.id
        try {
            disableChat(chatId)
            deleteChatUseCase.invoke(chatId)
        } finally {
            enableChat(chatId)
        }
    }

    private fun toggleUnreadFilter() = reducer.updateState { oldState ->
        oldState.copy(isUnreadOnly = !oldState.isUnreadOnly)
    }

    private fun enableChat(chatId: Id) = reducer.updateState { oldState ->
        oldState.copy(disabledChatIds = oldState.disabledChatIds - chatId)
    }

    private fun disableChat(chatId: Id) = reducer.updateState { oldState ->
        oldState.copy(disabledChatIds = oldState.disabledChatIds + chatId)
    }

    interface State {
        val chats: ImmutableList<UiChat>
        val hasChats: Boolean get() = chats.isNotEmpty()
        val isUnreadOnly: Boolean get() = false
        val unreadChatCount: Int get() = 0
    }

    private data class StateImpl(
        val originChats: List<Chat>,
        val disabledChatIds: Set<Id> = emptySet(),
        override val isUnreadOnly: Boolean = false,
    ) : State {
        override val hasChats: Boolean = originChats.isNotEmpty()
        override val unreadChatCount: Int = originChats.count { it.hasUnreadMessages }
        override val chats: ImmutableList<UiChat> = originChats
            .filter { !isUnreadOnly || it.hasUnreadMessages }
            .map { originChat ->
                UiChat(
                    origin = originChat,
                    isEnabled = !disabledChatIds.contains(originChat.id)
                )
            }
            .toImmutableList()
    }

}
