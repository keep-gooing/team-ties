package com.oleshchuk.teamties.data.tasks.remote

import com.oleshchuk.teamties.data.tasks.remote.dto.CreateTaskRequestDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TaskResponseDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TransitionRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface TasksApi {

    /**
     * Fetches the tasks assigned to the current user from the integration
     * service (`GET /api/tasks?assignee=me`).
     */
    @GET("api/tasks")
    suspend fun getMyTasks(
        @Query("assignee") assignee: String = "me",
    ): List<TaskResponseDto>

    /**
     * Creates a Jira task from a chat message (`POST /api/tasks`).
     */
    @POST("api/tasks")
    suspend fun createTask(
        @Body body: CreateTaskRequestDto,
    ): TaskResponseDto

    /**
     * Changes the status of a task (`POST /api/tasks/{key}/transition`).
     */
    @POST("api/tasks/{key}/transition")
    suspend fun transition(
        @Path("key") key: String,
        @Body body: TransitionRequestDto,
    ): TaskResponseDto

}
