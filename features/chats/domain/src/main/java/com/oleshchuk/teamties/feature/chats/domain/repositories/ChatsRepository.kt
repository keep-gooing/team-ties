package com.oleshchuk.teamties.feature.chats.domain.repositories

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat

interface ChatsRepository {

    fun getChats(): ListContainerFlow<Chat>

    suspend fun deleteChat(chatId: Id)

    suspend fun getChatById(chatId: Id): Chat

    /**
     * Re-reads the chat list from the server so that last messages and unread
     * counters reflect what happened while the list was off screen.
     */
    suspend fun refreshChats()

    /**
     * Returns the id of the direct chat with [matrixUserId], creating the
     * chat first if it does not exist yet.
     */
    suspend fun startDirectChat(matrixUserId: String): Id

}
