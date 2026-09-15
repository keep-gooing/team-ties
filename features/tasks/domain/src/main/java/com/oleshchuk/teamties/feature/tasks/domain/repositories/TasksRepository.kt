package com.oleshchuk.teamties.feature.tasks.domain.repositories

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task

interface TasksRepository {

    /**
     * Observe the list of tasks assigned to the current user. The returned flow
     * is reloadable (supports pull-to-refresh).
     */
    fun getMyTasks(): ListContainerFlow<Task>

    /**
     * Create a new task from a chat message, linked to [roomId].
     */
    suspend fun createTask(roomId: String, summary: String, description: String? = null): Task

    /**
     * Change the status of the task identified by [taskKey] to [targetStatus].
     */
    suspend fun changeStatus(taskKey: String, targetStatus: String): Task

}
