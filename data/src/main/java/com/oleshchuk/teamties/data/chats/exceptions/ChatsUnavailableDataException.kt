package com.oleshchuk.teamties.data.chats.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.feature.chats.domain.resources.ChatsStringProvider

/**
 * Thrown when the Matrix homeserver cannot be reached or rejects a chat
 * request (loading rooms, opening a room, sending a message).
 */
class ChatsUnavailableDataException(
    message: String = "Matrix homeserver is unreachable",
    cause: Throwable? = null,
) : RuntimeException(message, cause), WithLocalizedMessage {

    override fun getLocalizedErrorMessage(stringProviderStore: StringProviderStore): String {
        return stringProviderStore<ChatsStringProvider>().chatsUnavailableErrorMessage
    }

}
