package com.oleshchuk.teamties.data.tasks.exceptions

/**
 * Thrown when the integration service cannot be reached or returns an error
 * while loading tasks.
 */
class TasksUnavailableDataException(
    message: String = "Failed to load tasks from the integration service",
    cause: Throwable? = null,
) : RuntimeException(message, cause)
