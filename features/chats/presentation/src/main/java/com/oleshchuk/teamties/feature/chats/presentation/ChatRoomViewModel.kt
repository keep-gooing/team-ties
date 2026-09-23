package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.errorContainer
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.chats.domain.GetMessagesUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendMessageUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatRoomViewModel @Inject constructor(
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
) : AbstractViewModel() {

    private val _stateFlow = MutableStateFlow<Container<ImmutableList<Message>>>(pendingContainer())
    val stateFlow: StateFlow<Container<ImmutableList<Message>>> = _stateFlow

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending

    private var chatId: Id? = null

    /** Loads the history once per [id] (idempotent across recompositions). */
    fun load(id: String) {
        val newChatId = Id(id)
        if (chatId == newChatId) return
        chatId = newChatId
        reload()
    }

    fun reload() {
        val currentChatId = chatId ?: return
        coroutineScope.launch {
            _stateFlow.value = loadMessages(currentChatId)
        }
    }

    fun send(text: String) {
        val currentChatId = chatId ?: return
        if (text.isBlank() || _isSending.value) return
        coroutineScope.launch {
            _isSending.value = true
            try {
                sendMessageUseCase(currentChatId, text.trim())
                _stateFlow.value = loadMessages(currentChatId)
            } catch (e: Exception) {
                _stateFlow.value = errorContainer(e)
            } finally {
                _isSending.value = false
            }
        }
    }

    private suspend fun loadMessages(id: Id): Container<ImmutableList<Message>> {
        return try {
            successContainer(getMessagesUseCase(id).toImmutableList())
        } catch (e: Exception) {
            errorContainer(e)
        }
    }

    companion object {
        val EmptyMessages: ImmutableList<Message> = persistentListOf()
    }

}
