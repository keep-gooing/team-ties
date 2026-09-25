package com.oleshchuk.teamties.feature.tasks.domain

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task

interface GetMyTasksUseCase {

    operator fun invoke(): ListContainerFlow<Task>

}
