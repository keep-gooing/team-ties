package com.oleshchuk.teamties.feature.chats.domain.repositories

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.Message

interface MessagesRepository {

    suspend fun getMessages(chatId: Id): List<Message>

    suspend fun sendMessage(chatId: Id, text: String, clientId: String)

    suspend fun sendAttachment(chatId: Id, contentUri: String, clientId: String)

    suspend fun resolveAttachment(attachment: Attachment): String

}
