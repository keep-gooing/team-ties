package com.oleshchuk.teamties.feature.chats.domain

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat

interface GetChatsUseCase {

    operator fun invoke(): ListContainerFlow<Chat>

}
