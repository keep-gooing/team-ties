package com.oleshchuk.teamties.data.tasks

import com.oleshchuk.teamties.core.essentials.coroutines.rethrowWrapped
import com.oleshchuk.teamties.data.TasksDataRepository
import com.oleshchuk.teamties.data.tasks.entities.DataNewTask
import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.data.tasks.entities.DataTaskComment
import com.oleshchuk.teamties.data.tasks.entities.DataTaskDetails
import com.oleshchuk.teamties.data.tasks.exceptions.TasksUnavailableDataException
import com.oleshchuk.teamties.data.tasks.remote.TasksApi
import com.oleshchuk.teamties.data.tasks.remote.dto.CommentRequestDto
import com.oleshchuk.teamties.data.tasks.remote.dto.CreateTaskRequestDto
import com.oleshchuk.teamties.data.tasks.remote.dto.ErrorResponseDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TransitionRequestDto
import com.oleshchuk.teamties.data.tasks.remote.toDataTask
import com.oleshchuk.teamties.data.tasks.remote.toDataTaskComment
import com.oleshchuk.teamties.data.tasks.remote.toDataTaskDetails
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class TasksDataRepositoryImpl @Inject constructor(
    private val tasksApi: TasksApi,
) : TasksDataRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getMyTasks(): List<DataTask> = wrapErrors(DEFAULT_ERROR_MESSAGE) {
        tasksApi.getMyTasks(assignee = "me").map { it.toDataTask() }
    }

    override suspend fun getTaskDetails(taskKey: String): DataTaskDetails =
        wrapErrors("Failed to load task $taskKey") {
            tasksApi.getTaskDetails(taskKey).toDataTaskDetails()
        }

    override suspend fun addComment(taskKey: String, body: String): DataTaskComment =
        wrapErrors("Failed to add comment") {
            tasksApi.addComment(taskKey, CommentRequestDto(body)).toDataTaskComment()
        }

    override suspend fun createTask(newTask: DataNewTask): DataTask = wrapErrors("Failed to create task") {
        tasksApi.createTask(
            CreateTaskRequestDto(
                roomId = newTask.roomId.orEmpty(),
                summary = newTask.summary,
                description = newTask.description,
                priority = newTask.priority,
                dueDate = newTask.dueDate,
                status = newTask.status,
                assignToMe = newTask.assignToMe,
            )
        ).toDataTask()
    }

    override suspend fun transitionTask(taskKey: String, targetStatus: String): DataTask =
        wrapErrors("Failed to change task status") {
            tasksApi.transition(taskKey, TransitionRequestDto(status = targetStatus)).toDataTask()
        }

    private inline fun <T> wrapErrors(message: String, block: () -> T): T {
        return rethrowWrapped({ e ->
            TasksUnavailableDataException(message, e, (e as? HttpException)?.extractServerError())
        }, block)
    }

    private fun HttpException.extractServerError(): String? {
        return try {
            val body = response()?.errorBody()?.string() ?: return null
            json.decodeFromString<ErrorResponseDto>(body).error
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val DEFAULT_ERROR_MESSAGE = "Failed to load tasks from the integration service"
    }

}
