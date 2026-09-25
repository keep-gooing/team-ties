package com.oleshchuk.teamties.data.directory.exceptions

class DirectoryUnavailableDataException(
    message: String = "Failed to load the employee directory",
    cause: Throwable? = null,
) : RuntimeException(message, cause)
