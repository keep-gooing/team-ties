package com.oleshchuk.teamties.glue.chats

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.ChatsDataRepository
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Chat list backed by the Matrix homeserver.
 *
 * Must be a singleton: otherwise the use case that reads chats and the one
 * that deletes them get separate instances, and a deletion never reaches the
 * observed list.
 */
@Singleton
internal class ChatsRepositoryImpl @Inject constructor(
    private val dataRepository: ChatsDataRepository,
) : ChatsRepository {

    private val subject = ReloadableSource<List<Chat>> {
        emit(loadChats())
    }

    private suspend fun loadChats(): List<Chat> {
        return dataRepository.getChats().map { dataChat ->
            Chat.Default(
                id = Id(dataChat.roomId),
                title = dataChat.title,
                lastMessage = dataChat.lastMessage,
                unreadMessageCount = dataChat.unreadCount,
            )
        }
    }

    override fun getChats(): ListContainerFlow<Chat> {
        return subject.listen()
    }

    override suspend fun deleteChat(chatId: Id) {
        dataRepository.deleteChat(chatId.value)
        subject.updateIfSuccess { chats ->
            chats.filter { it.id != chatId }
        }
    }

    override suspend fun getChatById(chatId: Id): Chat {
        return subject.listen()
            .filterIsInstance<Container.Completed<List<Chat>>>()
            .first()
            .unwrap()
            .first { it.id == chatId }
    }

    override suspend fun refreshChats() {
        subject.set(successContainer(loadChats()))
    }

    override suspend fun startDirectChat(matrixUserId: String): Id {
        val chatId = Id(dataRepository.startDirectChat(matrixUserId))
        // Refresh the cached list right away. `reload()` would not do: its flow
        // runs only while somebody collects the chat list, and the list screen
        // is left behind as we navigate into the new conversation, so the new
        // room would stay missing until the cache expired.
        //
        // `/sync` does not always report a room created a moment earlier, so the
        // new chat is added by hand when the reload has not picked it up yet --
        // otherwise the list would look unchanged after starting a chat.
        val chats = loadChats()
        val merged = if (chats.any { it.id == chatId }) {
            chats
        } else {
            listOf(
                Chat.Default(
                    id = chatId,
                    title = matrixUserId.toReadableName(),
                    lastMessage = null,
                )
            ) + chats
        }
        subject.set(successContainer(merged))
        return chatId
    }

    /** `@alice:localhost` -> `alice`. */
    private fun String.toReadableName(): String {
        return removePrefix("@").substringBefore(':').ifBlank { this }
    }

}
