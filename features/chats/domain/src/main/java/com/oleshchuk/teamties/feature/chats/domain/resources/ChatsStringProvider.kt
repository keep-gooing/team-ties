package com.oleshchuk.teamties.feature.chats.domain.resources

import com.oleshchuk.teamties.core.essentials.resources.StringProvider
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat

interface ChatsStringProvider : StringProvider {
    val confirmDeleteDialogTitle: String

    /** Shown when the Matrix homeserver cannot be reached or refuses a request. */
    val chatsUnavailableErrorMessage: String

    fun confirmDeleteDialogMessage(chat: Chat): String
}
