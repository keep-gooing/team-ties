package com.oleshchuk.teamties.data.tasks.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.feature.tasks.domain.resources.TasksStringProvider

/**
 * Thrown when the integration service cannot be reached or returns an error
 * while loading tasks.
 */
class TasksUnavailableDataException(
    message: String = "Failed to load tasks from the integration service",
    cause: Throwable? = null,
    private val serverError: String? = null,
) : RuntimeException(message, cause), WithLocalizedMessage {

    override fun getLocalizedErrorMessage(stringProviderStore: StringProviderStore): String {
        return serverError ?: stringProviderStore<TasksStringProvider>().tasksUnavailableErrorMessage
    }

}
