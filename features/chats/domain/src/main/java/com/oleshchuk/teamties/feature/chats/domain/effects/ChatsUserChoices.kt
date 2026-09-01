package com.oleshchuk.teamties.feature.chats.domain.effects

import com.oleshchuk.teamties.feature.chats.domain.entities.Chat

internal interface ChatsUserChoices {

    suspend fun confirmChatRemoval(chat: Chat): Boolean

}
