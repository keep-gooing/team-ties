package com.oleshchuk.teamties.glue.chats

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.ChatsDataRepository
import com.oleshchuk.teamties.data.chats.entities.DataAttachment
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.chats.domain.repositories.MessagesRepository
import com.oleshchuk.teamties.glue.chats.mappers.mapChatsErrors
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class MessagesRepositoryImpl @Inject constructor(
    private val dataRepository: ChatsDataRepository,
) : MessagesRepository {

    override suspend fun getMessages(chatId: Id): List<Message> {
        return mapChatsErrors { dataRepository.getMessages(chatId.value) }.map { dataMessage ->
            val attachment = dataMessage.attachment?.toAttachment()
            Message(
                id = Id(dataMessage.id),
                sender = dataMessage.sender,
                text = if (attachment != null) "" else dataMessage.body,
                sentAt = dataMessage.sentAt,
                isMine = dataMessage.isMine,
                attachment = attachment,
            )
        }
    }

    override suspend fun sendMessage(chatId: Id, text: String, clientId: String) {
        mapChatsErrors { dataRepository.sendMessage(chatId.value, text, clientId) }
    }

    override suspend fun sendAttachment(chatId: Id, contentUri: String, clientId: String) {
        mapChatsErrors { dataRepository.sendAttachment(chatId.value, contentUri, clientId) }
    }

    override suspend fun resolveAttachment(attachment: Attachment): String {
        return mapChatsErrors { dataRepository.downloadAttachment(attachment.toDataAttachment()) }
    }

    private fun DataAttachment.toAttachment() = Attachment(
        kind = if (isImage) Attachment.Kind.Image else Attachment.Kind.File,
        source = mxcUri,
        name = name,
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        width = width,
        height = height,
    )

    private fun Attachment.toDataAttachment() = DataAttachment(
        isImage = kind == Attachment.Kind.Image,
        mxcUri = source,
        name = name,
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        width = width,
        height = height,
    )

}
