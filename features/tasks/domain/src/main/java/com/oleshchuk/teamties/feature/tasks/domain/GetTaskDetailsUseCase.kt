package com.oleshchuk.teamties.feature.tasks.domain

import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails

interface GetTaskDetailsUseCase {

    suspend operator fun invoke(taskKey: String): TaskDetails

}
