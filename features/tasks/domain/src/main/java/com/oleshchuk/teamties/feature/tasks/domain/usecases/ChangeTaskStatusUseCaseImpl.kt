package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import javax.inject.Inject

internal class ChangeTaskStatusUseCaseImpl @Inject constructor(
    private val repository: TasksRepository,
) : ChangeTaskStatusUseCase {

    override suspend fun invoke(taskKey: String, targetStatus: String): Task {
        return repository.changeStatus(taskKey, targetStatus)
    }

}
