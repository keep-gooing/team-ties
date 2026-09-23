package com.oleshchuk.teamties.feature.chats.domain

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Message

interface GetMessagesUseCase {

    /** Loads the message history of [chatId], oldest first. */
    suspend operator fun invoke(chatId: Id): List<Message>

}

interface SendMessageUseCase {

    suspend operator fun invoke(chatId: Id, text: String)

}

interface RefreshChatsUseCase {

    /** Pulls fresh chats (last message, unread counters) from the server. */
    suspend operator fun invoke()

}

interface StartChatUseCase {

    /**
     * Opens the existing direct chat with [matrixUserId] or creates one,
     * and returns its chat id.
     */
    suspend operator fun invoke(matrixUserId: String): Id

}
