package com.oleshchuk.teamties.feature.chats.presentation.effects

import com.oleshchuk.teamties.core.essentials.dialogs.DialogConfig
import com.oleshchuk.teamties.core.essentials.dialogs.Dialogs
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.presentation.resources.ChatsStringProvider
import javax.inject.Inject

internal class ChatsUserChoicesImpl @Inject constructor(
    private val dialogs: Dialogs,
    private val chatsStringProvider: ChatsStringProvider,
    private val coreStringProvider: CoreStringProvider,
) : ChatsUserChoices {

    override suspend fun confirmChatRemoval(chat: Chat): Boolean {
        val config = DialogConfig.Default(
            title = chatsStringProvider.confirmDeleteDialogTitle,
            message = chatsStringProvider.confirmDeleteDialogMessage(chat),
            positiveButton = coreStringProvider.deleteAction,
            negativeButton = coreStringProvider.cancelAction,
        )
        return dialogs.showAlertDialog(config)
    }

}
