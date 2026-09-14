package com.oleshchuk.teamties.data.tasks.entities

/**
 * Data-layer representation of a task returned by the integration service.
 * Decoupled from both the wire DTO and the domain entity.
 */
data class DataTask(
    val id: String,
    val key: String,
    val title: String,
    val status: String,
    val assignee: String?,
    val url: String,
    val updatedAt: String,
)
