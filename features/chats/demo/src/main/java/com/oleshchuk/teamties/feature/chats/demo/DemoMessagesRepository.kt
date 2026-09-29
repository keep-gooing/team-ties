package com.oleshchuk.teamties.feature.chats.demo

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.chats.domain.repositories.MessagesRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoMessagesRepository @Inject constructor() : MessagesRepository {

    private val messagesByChat = mutableMapOf<Id, MutableList<Message>>()
    private var nextId = 0L

    override suspend fun getMessages(chatId: Id): List<Message> {
        delay(500)
        return messagesByChat.getOrPut(chatId) { defaultConversation().toMutableList() }.toList()
    }

    override suspend fun sendMessage(chatId: Id, text: String, clientId: String) {
        delay(300)
        messagesByChat.getOrPut(chatId) { defaultConversation().toMutableList() }
            .add(
                Message(
                    id = Id(++nextId),
                    sender = "me",
                    text = text,
                    sentAt = System.currentTimeMillis(),
                    isMine = true,
                )
            )
    }

    override suspend fun sendAttachment(chatId: Id, contentUri: String, clientId: String) {
        delay(600)
        messagesByChat.getOrPut(chatId) { defaultConversation().toMutableList() }
            .add(
                Message(
                    id = Id(++nextId),
                    sender = "me",
                    text = "",
                    sentAt = System.currentTimeMillis(),
                    isMine = true,
                    attachment = Attachment(
                        kind = Attachment.Kind.Image,
                        source = contentUri,
                        name = contentUri.substringAfterLast('/'),
                        mimeType = null,
                        sizeBytes = null,
                    ),
                )
            )
    }

    override suspend fun resolveAttachment(attachment: Attachment): String {
        return attachment.source
    }

    private fun defaultConversation(): List<Message> {
        val now = System.currentTimeMillis()
        return listOf(
            Message(
                id = Id(++nextId),
                sender = "alice",
                text = "Hi! Did you get a chance to look at the sprint board?",
                sentAt = now - 3_600_000,
                isMine = false,
            ),
            Message(
                id = Id(++nextId),
                sender = "me",
                text = "Yes, I moved two tasks to In Progress.",
                sentAt = now - 3_500_000,
                isMine = true,
            ),
        )
    }

}
