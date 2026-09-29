package com.oleshchuk.teamties.feature.chats.presentation.resources

import com.oleshchuk.teamties.feature.chats.domain.entities.Chat

interface ChatsStringProvider {
    val confirmDeleteDialogTitle: String

    val chatsUnavailableErrorMessage: String

    fun confirmDeleteDialogMessage(chat: Chat): String
}
