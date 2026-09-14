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

}
