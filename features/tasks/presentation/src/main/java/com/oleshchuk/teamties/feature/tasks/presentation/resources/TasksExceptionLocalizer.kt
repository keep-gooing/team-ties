package com.oleshchuk.teamties.feature.tasks.presentation.resources

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.tasks.domain.exceptions.TasksUnavailableException
import javax.inject.Inject

internal class TasksExceptionLocalizer @Inject constructor(
    private val stringProvider: TasksStringProvider,
) : ExceptionLocalizer {

    override fun localize(exception: Exception): String? = when (exception) {
        is TasksUnavailableException -> exception.serverError ?: stringProvider.tasksUnavailableErrorMessage
        else -> null
    }

}
