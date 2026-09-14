package com.oleshchuk.teamties.feature.tasks.domain

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task

interface GetMyTasksUseCase {

    /**
     * Observe the list of tasks assigned to the current user.
     */
    operator fun invoke(): ListContainerFlow<Task>

}
