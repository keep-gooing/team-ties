package com.oleshchuk.teamties.feature.tasks.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

data class TaskDetails(
    val task: Task,
    val description: String? = null,
    val reporter: String? = null,
    val createdAtMillis: Long = 0L,
    val chatId: Id? = null,
    val transitions: List<TaskTransition> = emptyList(),
    val comments: List<TaskComment> = emptyList(),
)

data class TaskTransition(
    val id: String,
    val name: String,
    val targetStatus: TaskStatus,
)

data class TaskComment(
    val id: String,
    val author: String,
    val body: String,
    val createdAtMillis: Long,
)
