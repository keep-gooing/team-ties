package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.feature.tasks.domain.AddTaskCommentUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import javax.inject.Inject

internal class AddTaskCommentUseCaseImpl @Inject constructor(
    private val repository: TasksRepository,
) : AddTaskCommentUseCase {

    override suspend fun invoke(taskKey: String, body: String): TaskComment? {
        val text = body.trim()
        if (text.isEmpty()) return null
        return repository.addComment(taskKey, text)
    }

}
