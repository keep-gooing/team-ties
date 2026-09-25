package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.feature.tasks.domain.GetTaskDetailsUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import javax.inject.Inject

internal class GetTaskDetailsUseCaseImpl @Inject constructor(
    private val repository: TasksRepository,
) : GetTaskDetailsUseCase {

    override suspend fun invoke(taskKey: String): TaskDetails {
        return repository.getTaskDetails(taskKey)
    }

}
