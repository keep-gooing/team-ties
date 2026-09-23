package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.containerMap
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.WithMviState
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.chats.domain.DeleteChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.RefreshChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ChatsViewModel @Inject constructor(
    getChatsUseCase: GetChatsUseCase,
    private val deleteChatUseCase: DeleteChatUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val refreshChatsUseCase: RefreshChatsUseCase,
    private val router: ChatsRouter,
) : AbstractViewModel(),
    WithMviState<ChatsViewModel.State> {

    private val reducer = getChatsUseCase.invoke()
        .containerMap { it.toImmutableList() }
        .toReducer(
            initialState = ::StateImpl,
            nextState = StateImpl::copy,
        )

    val stateFlow: StateFlow<Container<State>> = reducer.stateFlow

    fun executeAction(action: ChatsAction) = when (action) {
        is ChatsAction.DeleteChat -> deleteChat(chatId = action.chatId)
        is ChatsAction.OpenChat -> router.openChat(action.chatId.value, action.title)
        is ChatsAction.CreateChat -> router.launchDirectory()
        is ChatsAction.OpenTasks -> router.launchTasks()
        is ChatsAction.OpenDirectory -> router.launchDirectory()
        is ChatsAction.OpenCalendar -> router.launchCalendar()
        is ChatsAction.OpenSearch -> router.launchSearch()
        is ChatsAction.CreateTask -> createTask(action.roomId, action.summary)
    }

    /**
     * Re-reads the chats so the list shows the latest message of every chat
     * without having to open it. Called whenever the list comes back on screen
     * (for example after leaving a conversation).
     *
     * Failures are ignored on purpose: the already displayed list is more
     * useful here than an error screen replacing it.
     */
    fun refresh() = launch {
        try {
            refreshChatsUseCase()
        } catch (_: Exception) {
            // keep showing the previously loaded chats
        }
    }

    private fun createTask(roomId: String, summary: String) = launch {
        createTaskUseCase(roomId = roomId, summary = summary)
    }

    private fun deleteChat(chatId: Id) = launch {
        try {
            disableChat(chatId)
            deleteChatUseCase.invoke(chatId)
        } finally {
            enableChat(chatId)
        }
    }

    private fun enableChat(chatId: Id) = reducer.updateState { oldState ->
        oldState.copy(disabledChatIds = oldState.disabledChatIds - chatId)
    }

    private fun disableChat(chatId: Id) = reducer.updateState { oldState ->
        oldState.copy(disabledChatIds = oldState.disabledChatIds + chatId)
    }

    interface State {
        val chats: ImmutableList<UiChat>
    }

    private data class StateImpl(
        val originChats: List<Chat>,
        val disabledChatIds: Set<Id> = emptySet(),
    ) : State {
        override val chats: ImmutableList<UiChat> = originChats
            .map { originChat ->
                UiChat(
                    origin = originChat,
                    isEnabled = !disabledChatIds.contains(originChat.id)
                )
            }
            .toImmutableList()
    }

}
