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
import com.oleshchuk.teamties.glue.chats.mappers.mapChatsErrors

@Singleton
internal class ChatsRepositoryImpl @Inject constructor(
    private val dataRepository: ChatsDataRepository,
) : ChatsRepository {

    private val subject = ReloadableSource<List<Chat>> {
        emit(loadChats())
    }

    private suspend fun loadChats(): List<Chat> {
        return mapChatsErrors { dataRepository.getChats() }.map { dataChat ->
            Chat.Default(
                id = Id(dataChat.roomId),
                title = dataChat.title,
                lastMessage = dataChat.lastMessage,
                unreadMessageCount = dataChat.unreadCount,
                lastMessageAt = dataChat.lastActivityAt,
            )
        }
    }

    override fun getChats(): ListContainerFlow<Chat> {
        return subject.listen()
    }

    override suspend fun deleteChat(chatId: Id) {
        mapChatsErrors { dataRepository.deleteChat(chatId.value) }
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

    override suspend fun startDirectChat(userId: Id): Id {
        val chatId = Id(mapChatsErrors { dataRepository.startDirectChat(userId.value) })
        val chats = loadChats()
        val merged = if (chats.any { it.id == chatId }) {
            chats
        } else {
            listOf(
                Chat.Default(
                    id = chatId,
                    title = userId.value.toReadableName(),
                    lastMessage = null,
                )
            ) + chats
        }
        subject.set(successContainer(merged))
        return chatId
    }

    private fun String.toReadableName(): String {
        return removePrefix("@").substringBefore(':').ifBlank { this }
    }

}
