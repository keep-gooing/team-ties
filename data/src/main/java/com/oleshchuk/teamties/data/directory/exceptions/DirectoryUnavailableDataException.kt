package com.oleshchuk.teamties.data.directory.exceptions

/** Thrown when the integration service cannot serve directory data. */
class DirectoryUnavailableDataException(
    message: String = "Failed to load the employee directory",
    cause: Throwable? = null,
) : RuntimeException(message, cause)
