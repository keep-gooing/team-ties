package com.oleshchuk.teamties.feature.chats.demo

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.chats.domain.repositories.MessagesRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoMessagesRepository @Inject constructor(
    private val store: DemoConversationStore,
) : MessagesRepository {

    override suspend fun getMessages(chatId: Id): List<Message> {
        delay(500)
        return store.messages(chatId)
    }

    override suspend fun sendMessage(chatId: Id, text: String, clientId: String) {
        delay(300)
        store.append(chatId) { id ->
            Message(
                id = id,
                sender = "me",
                text = text,
                sentAt = System.currentTimeMillis(),
                isMine = true,
            )
        }
    }

    override suspend fun sendAttachment(chatId: Id, contentUri: String, clientId: String) {
        delay(600)
        store.append(chatId) { id ->
            Message(
                id = id,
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
        }
    }

    override suspend fun resolveAttachment(attachment: Attachment): String {
        return attachment.source
    }

}
