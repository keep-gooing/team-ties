package com.oleshchuk.teamties.feature.chats.presentation.resources

import android.content.Context
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.presentation.resources.ChatsStringProvider
import com.oleshchuk.teamties.feature.chats.presentation.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ChatsStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
): ChatsStringProvider {
    override val confirmDeleteDialogTitle: String = context.getString(R.string.chats_chat_removal)

    override val chatsUnavailableErrorMessage: String =
        context.getString(R.string.chats_error_unavailable)

    override fun confirmDeleteDialogMessage(chat: Chat): String {
        return context.getString(R.string.chats_confirm_delete_message, chat.title)
    }
}
