package com.oleshchuk.teamties.feature.tasks.domain

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation

interface CreateTaskUseCase {

    suspend operator fun invoke(newTask: NewTask): TaskCreation

    suspend operator fun invoke(
        chatId: Id,
        summary: String,
        description: String? = null,
    ): TaskCreation = invoke(NewTask(summary = summary, description = description, chatId = chatId))

}
