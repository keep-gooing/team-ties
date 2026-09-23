package com.oleshchuk.teamties.feature.chats.domain.repositories

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Message

interface MessagesRepository {

    /** Message history of [chatId], oldest first. */
    suspend fun getMessages(chatId: Id): List<Message>

    suspend fun sendMessage(chatId: Id, text: String)

}
