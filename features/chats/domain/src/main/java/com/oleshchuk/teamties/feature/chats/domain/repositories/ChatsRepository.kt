package com.oleshchuk.teamties.feature.chats.domain.repositories

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat

interface ChatsRepository {

    fun getChats(): ListContainerFlow<Chat>

    suspend fun deleteChat(chatId: Id)

    suspend fun getChatById(chatId: Id): Chat

    suspend fun refreshChats()

    suspend fun startDirectChat(userId: Id): Id

}
