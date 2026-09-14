package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.tasks.domain.GetMyTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import javax.inject.Inject

internal class GetMyTasksUseCaseImpl @Inject constructor(
    private val repository: TasksRepository,
) : GetMyTasksUseCase {

    override fun invoke(): ListContainerFlow<Task> {
        return repository.getMyTasks()
    }

}
