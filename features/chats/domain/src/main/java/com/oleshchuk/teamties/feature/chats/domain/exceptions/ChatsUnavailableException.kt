package com.oleshchuk.teamties.feature.chats.domain.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

class ChatsUnavailableException(
    cause: Throwable? = null,
) : AbstractAppException("Chats are unavailable", cause)
