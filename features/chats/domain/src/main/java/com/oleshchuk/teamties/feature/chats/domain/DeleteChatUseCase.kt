package com.oleshchuk.teamties.feature.chats.domain

import com.oleshchuk.teamties.core.essentials.entities.Id

interface DeleteChatUseCase {

    /**
     * Delete the chat specified by [chatId].
     */
    suspend operator fun invoke(chatId: Id)

}
