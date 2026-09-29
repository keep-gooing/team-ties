package com.oleshchuk.teamties.feature.chats.presentation.effects

import com.oleshchuk.teamties.feature.chats.domain.entities.Chat

interface ChatsUserChoices {

    suspend fun confirmChatRemoval(chat: Chat): Boolean

}
