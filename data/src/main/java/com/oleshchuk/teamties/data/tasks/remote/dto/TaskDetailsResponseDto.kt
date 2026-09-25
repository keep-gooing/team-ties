package com.oleshchuk.teamties.data.tasks.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class TaskDetailsResponseDto(
    val task: TaskResponseDto,
    val description: String? = null,
    val reporter: String? = null,
    val createdAt: String = "",
    val roomId: String? = null,
    val transitions: List<TaskTransitionDto> = emptyList(),
    val comments: List<TaskCommentDto> = emptyList(),
)

@Serializable
internal data class TaskTransitionDto(
    val id: String,
    val name: String,
    val toStatus: String,
)

@Serializable
internal data class TaskCommentDto(
    val id: String,
    val author: String,
    val body: String,
    val createdAt: String,
)

@Serializable
internal data class CommentRequestDto(
    val body: String,
)
