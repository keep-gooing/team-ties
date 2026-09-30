package com.oleshchuk.teamties.glue.chats.mappers

import com.oleshchuk.teamties.data.chats.exceptions.ChatsUnavailableDataException
import com.oleshchuk.teamties.feature.chats.domain.exceptions.ChatsUnavailableException
import com.oleshchuk.teamties.glue.rethrowMapped

internal inline fun <T> mapChatsErrors(block: () -> T): T {
    return rethrowMapped<ChatsUnavailableDataException, T>({ ChatsUnavailableException(it) }, block)
}
