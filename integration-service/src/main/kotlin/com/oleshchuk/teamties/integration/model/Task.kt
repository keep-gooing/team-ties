package com.oleshchuk.teamties.integration.model

import kotlinx.serialization.Serializable

/**
 * Internal, normalized representation of a Jira issue exposed by the REST API.
 * Independent of Jira's wire format so future sources (e.g. other trackers)
 * can map onto the same model.
 */
@Serializable
data class Task(
    val id: String,
    val key: String,
    val title: String,
    val status: String,
    val assignee: String?,
    val url: String,
    val updatedAt: String,
)
