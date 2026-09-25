package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.exceptions.EmptyTaskSummaryException
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import javax.inject.Inject

internal class CreateTaskUseCaseImpl @Inject constructor(
    private val repository: TasksRepository,
) : CreateTaskUseCase {

    override suspend fun invoke(newTask: NewTask): TaskCreation {
        val trimmed = newTask.summary.trim()
        if (trimmed.isEmpty()) throw EmptyTaskSummaryException()
        val summary = fitSummary(trimmed)
        val description = listOfNotNull(
            trimmed.takeIf { it != summary },
            newTask.description?.trim()?.takeIf { it.isNotEmpty() },
        ).joinToString("\n\n").takeIf { it.isNotEmpty() }
        return repository.createTask(newTask.copy(summary = summary, description = description))
    }

    private fun fitSummary(summary: String): String {
        if (summary.length <= MaxSummaryLength) return summary
        val cut = summary.substring(0, MaxSummaryLength - 1)
        val boundary = cut.lastIndexOf(' ').takeIf { it >= MaxSummaryLength / 2 } ?: cut.length
        return cut.substring(0, boundary).trimEnd() + "…"
    }

    private companion object {
        const val MaxSummaryLength = 255
    }

}
