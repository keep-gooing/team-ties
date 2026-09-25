package com.oleshchuk.teamties.data.tasks.exceptions

class TasksUnavailableDataException(
    message: String = "Failed to load tasks from the integration service",
    cause: Throwable? = null,
    val serverError: String? = null,
) : RuntimeException(message, cause)
