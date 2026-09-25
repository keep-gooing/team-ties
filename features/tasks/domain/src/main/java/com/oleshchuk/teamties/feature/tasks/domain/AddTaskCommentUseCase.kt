package com.oleshchuk.teamties.feature.tasks.domain

import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment

interface AddTaskCommentUseCase {

    suspend operator fun invoke(taskKey: String, body: String): TaskComment?

}
