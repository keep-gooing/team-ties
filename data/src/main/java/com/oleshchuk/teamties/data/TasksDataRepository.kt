package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.tasks.entities.DataTask

interface TasksDataRepository {

    /**
     * Loads the tasks assigned to the current user from the integration service.
     *
     * @throws com.oleshchuk.teamties.data.tasks.exceptions.TasksUnavailableDataException
     *   if the service is unreachable or returns an error.
     */
    suspend fun getMyTasks(): List<DataTask>

    /**
     * Creates a task linked to [roomId] and returns it.
     */
    suspend fun createTask(roomId: String, summary: String, description: String?): DataTask

    /**
     * Changes the status of [taskKey] to [targetStatus] and returns the updated task.
     */
    suspend fun transitionTask(taskKey: String, targetStatus: String): DataTask

}
