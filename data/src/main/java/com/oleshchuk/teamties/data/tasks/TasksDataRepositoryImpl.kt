package com.oleshchuk.teamties.data.tasks

import com.oleshchuk.teamties.data.TasksDataRepository
import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.data.tasks.exceptions.TasksUnavailableDataException
import com.oleshchuk.teamties.data.tasks.remote.TasksApi
import com.oleshchuk.teamties.data.tasks.remote.dto.CreateTaskRequestDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TransitionRequestDto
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

    override suspend fun createTask(roomId: String, summary: String, description: String?): DataTask {
        return try {
            tasksApi.createTask(
                CreateTaskRequestDto(roomId = roomId, summary = summary, description = description)
            ).toDataTask()
        } catch (e: Exception) {
            throw TasksUnavailableDataException("Failed to create task", e)
        }
    }

    override suspend fun transitionTask(taskKey: String, targetStatus: String): DataTask {
        return try {
            tasksApi.transition(taskKey, TransitionRequestDto(status = targetStatus)).toDataTask()
        } catch (e: Exception) {
            throw TasksUnavailableDataException("Failed to change task status", e)
        }
    }

}
