package com.oleshchuk.teamties.feature.tasks.domain

import com.oleshchuk.teamties.feature.tasks.domain.entities.Task

interface ChangeTaskStatusUseCase {

    suspend operator fun invoke(taskKey: String, targetStatus: String): Task

}
