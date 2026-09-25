package com.oleshchuk.teamties.feature.tasks.domain.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

class TasksUnavailableException(
    val serverError: String? = null,
    cause: Throwable? = null,
) : AbstractAppException("Tasks are unavailable", cause)
