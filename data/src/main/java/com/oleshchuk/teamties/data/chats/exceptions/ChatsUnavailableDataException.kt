package com.oleshchuk.teamties.data.chats.exceptions

class ChatsUnavailableDataException(
    message: String = "Matrix homeserver is unreachable",
    cause: Throwable? = null,
) : RuntimeException(message, cause)
