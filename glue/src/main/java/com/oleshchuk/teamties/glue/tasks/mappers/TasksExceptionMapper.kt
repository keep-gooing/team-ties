package com.oleshchuk.teamties.glue.tasks.mappers

import com.oleshchuk.teamties.data.tasks.exceptions.TasksUnavailableDataException
import com.oleshchuk.teamties.feature.tasks.domain.exceptions.TasksUnavailableException
import com.oleshchuk.teamties.glue.rethrowMapped

internal inline fun <T> mapTasksErrors(block: () -> T): T {
    return rethrowMapped<TasksUnavailableDataException, T>({ TasksUnavailableException(it.serverError, it) }, block)
}
