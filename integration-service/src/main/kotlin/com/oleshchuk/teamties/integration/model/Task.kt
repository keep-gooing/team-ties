package com.oleshchuk.teamties.integration.model

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: String,
    val key: String,
    val title: String,
    val status: String,
    val assignee: String?,
    val url: String,
    val updatedAt: String,
    val priority: String? = null,
    val dueDate: String? = null,
    val warnings: List<String> = emptyList(),
)

object TaskWarnings {
    const val EXTRAS_DROPPED = "extras_dropped"
    const val CHAT_SYNC_UNAVAILABLE = "chat_sync_unavailable"
    const val STATUS_NOT_APPLIED = "status_not_applied"
}

@Serializable
data class TaskDetails(
    val task: Task,
    val description: String? = null,
    val reporter: String? = null,
    val createdAt: String = "",
    val roomId: String? = null,
    val transitions: List<TaskTransition> = emptyList(),
    val comments: List<TaskComment> = emptyList(),
)

@Serializable
data class TaskTransition(
    val id: String,
    val name: String,
    val toStatus: String,
)

@Serializable
data class TaskComment(
    val id: String,
    val author: String,
    val body: String,
    val createdAt: String,
)
