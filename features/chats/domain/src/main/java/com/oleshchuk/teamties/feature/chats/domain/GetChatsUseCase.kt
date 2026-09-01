package com.oleshchuk.teamties.feature.chats.domain

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat

interface GetChatsUseCase {

    /**
     * Observe the list of all available chats.
     */
    operator fun invoke(): ListContainerFlow<Chat>

}
