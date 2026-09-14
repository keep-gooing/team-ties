package com.oleshchuk.teamties.data.tasks.remote.dto

import kotlinx.serialization.Serializable

/**
 * Wire DTO matching the JSON returned by the integration service
 * `GET /api/tasks` endpoint (camelCase field names).
 */
@Serializable
internal data class TaskResponseDto(
    val id: String,
    val key: String,
    val title: String,
    val status: String,
    val assignee: String? = null,
    val url: String,
    val updatedAt: String,
)
