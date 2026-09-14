package com.oleshchuk.teamties.data.tasks

import com.oleshchuk.teamties.data.TasksDataRepository
import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.data.tasks.exceptions.TasksUnavailableDataException
import com.oleshchuk.teamties.data.tasks.remote.TasksApi
import com.oleshchuk.teamties.data.tasks.remote.toDataTask
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class TasksDataRepositoryImpl @Inject constructor(
    private val tasksApi: TasksApi,
) : TasksDataRepository {

    override suspend fun getMyTasks(): List<DataTask> {
        return try {
            tasksApi.getMyTasks(assignee = "me").map { it.toDataTask() }
        } catch (e: Exception) {
            throw TasksUnavailableDataException(cause = e)
        }
    }

}
