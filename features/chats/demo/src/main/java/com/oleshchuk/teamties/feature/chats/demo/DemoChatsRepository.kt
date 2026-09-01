package com.oleshchuk.teamties.feature.chats.demo

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoChatsRepository @Inject constructor() : ChatsRepository {

    private val subject = ReloadableSource<List<Chat>> {
        delay(1000)
        emit(listOf(
            Chat.Default(
                id = Id(1),
                title = "John",
                lastMessage = "Hello!",
                unreadMessageCount = 19,
            ),
            Chat.Default(
                id = Id(2),
                title = "Jane",
                lastMessage = "Lorem Ipsum Test Test",
                unreadMessageCount = 1,
            ),
            Chat.Default(
                id = Id(3),
                title = "Gandalf the White",
                lastMessage = null,
                unreadMessageCount = 0,
            ),
        ))
    }

    override fun getChats(): ListContainerFlow<Chat> {
        return subject.listen()
    }

    override suspend fun deleteChat(chatId: Id) {
        delay(1000)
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
}
