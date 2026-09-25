package com.oleshchuk.teamties.feature.tasks.domain.repositories

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails

interface TasksRepository {

    fun getMyTasks(): ListContainerFlow<Task>

    suspend fun getTaskDetails(taskKey: String): TaskDetails

    suspend fun createTask(newTask: NewTask): TaskCreation

    suspend fun changeStatus(taskKey: String, targetStatus: String): Task

    suspend fun addComment(taskKey: String, body: String): TaskComment

}
