package com.oleshchuk.teamties.glue.chats

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.ChatsDataRepository
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.chats.domain.repositories.MessagesRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class MessagesRepositoryImpl @Inject constructor(
    private val dataRepository: ChatsDataRepository,
) : MessagesRepository {

    override suspend fun getMessages(chatId: Id): List<Message> {
        return dataRepository.getMessages(chatId.value).map { dataMessage ->
            Message(
                id = Id(dataMessage.id),
                sender = dataMessage.sender,
                text = dataMessage.body,
                sentAt = dataMessage.sentAt,
                isMine = dataMessage.isMine,
            )
        }
    }

    override suspend fun sendMessage(chatId: Id, text: String) {
        dataRepository.sendMessage(chatId.value, text)
    }

}
