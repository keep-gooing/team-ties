package com.oleshchuk.teamties.data.tasks.remote

import com.oleshchuk.teamties.data.tasks.remote.dto.TaskResponseDto
import retrofit2.http.GET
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

}
