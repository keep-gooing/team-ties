package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.getOrNull
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskSimilarity
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

internal class FindSimilarTasksUseCaseImpl @Inject constructor(
    private val repository: TasksRepository,
) : FindSimilarTasksUseCase {

    override suspend fun invoke(summary: String): List<Task> {
        val tasks = withTimeoutOrNull(LoadTimeoutMillis) {
            repository.getMyTasks().first { it.getOrNull() != null }.getOrNull()
        }.orEmpty()
        return TaskSimilarity.findSimilar(summary, tasks)
    }

    private companion object {
        const val LoadTimeoutMillis = 2_000L
    }

}
