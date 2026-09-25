package com.oleshchuk.teamties.data.tasks.remote

import com.oleshchuk.teamties.data.tasks.remote.dto.CommentRequestDto
import com.oleshchuk.teamties.data.tasks.remote.dto.CreateTaskRequestDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TaskCommentDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TaskDetailsResponseDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TaskResponseDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TransitionRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface TasksApi {

    @GET("api/tasks")
    suspend fun getMyTasks(
        @Query("assignee") assignee: String = "me",
    ): List<TaskResponseDto>

    @GET("api/tasks/{key}")
    suspend fun getTaskDetails(
        @Path("key") key: String,
    ): TaskDetailsResponseDto

    @POST("api/tasks/{key}/comments")
    suspend fun addComment(
        @Path("key") key: String,
        @Body body: CommentRequestDto,
    ): TaskCommentDto

    @POST("api/tasks")
    suspend fun createTask(
        @Body body: CreateTaskRequestDto,
    ): TaskResponseDto

    @POST("api/tasks/{key}/transition")
    suspend fun transition(
        @Path("key") key: String,
        @Body body: TransitionRequestDto,
    ): TaskResponseDto

}
