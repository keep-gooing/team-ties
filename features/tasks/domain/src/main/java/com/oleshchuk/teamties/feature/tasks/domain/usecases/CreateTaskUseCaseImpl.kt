package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import javax.inject.Inject

internal class CreateTaskUseCaseImpl @Inject constructor(
    private val repository: TasksRepository,
) : CreateTaskUseCase {

    override suspend fun invoke(roomId: String, summary: String, description: String?): Task {
        return repository.createTask(roomId, summary, description)
    }

}
