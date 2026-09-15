package com.oleshchuk.teamties.feature.tasks.domain

import com.oleshchuk.teamties.feature.tasks.domain.entities.Task

interface ChangeTaskStatusUseCase {

    /**
     * Change the status of task [taskKey] to [targetStatus].
     */
    suspend operator fun invoke(taskKey: String, targetStatus: String): Task

}
