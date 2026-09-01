package com.oleshchuk.teamties.feature.chats.domain.exceptions.base

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException
import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.feature.chats.domain.resources.ChatsStringProvider

abstract class AbstractChatsAppException(
    message: String,
    cause: Throwable? = null,
) : AbstractAppException(message, cause), WithLocalizedMessage {

    override fun getLocalizedErrorMessage(stringProviderStore: StringProviderStore): String {
        return getLocalizedErrorMessage(stringProviderStore<ChatsStringProvider>())
    }

    abstract fun getLocalizedErrorMessage(stringProvider: ChatsStringProvider): String
}
