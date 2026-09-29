package com.oleshchuk.teamties.feature.chats.presentation.resources

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.chats.domain.exceptions.ChatsUnavailableException
import javax.inject.Inject

internal class ChatsExceptionLocalizer @Inject constructor(
    private val stringProvider: ChatsStringProvider,
) : ExceptionLocalizer {

    override fun localize(exception: Exception): String? = when (exception) {
        is ChatsUnavailableException -> stringProvider.chatsUnavailableErrorMessage
        else -> null
    }

}
