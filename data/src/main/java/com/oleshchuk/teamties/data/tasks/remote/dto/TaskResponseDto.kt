package com.oleshchuk.teamties.data.tasks.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class TaskResponseDto(
    val id: String,
    val key: String,
    val title: String,
    val status: String,
    val assignee: String? = null,
    val url: String,
    val updatedAt: String,
    val priority: String? = null,
    val dueDate: String? = null,
    val warnings: List<String> = emptyList(),
)
