package com.oleshchuk.teamties.integration.jira

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JiraChangelogPageDto(
    val startAt: Int = 0,
    val maxResults: Int = 0,
    val total: Int? = null,
    val isLast: Boolean? = null,
    val values: List<JiraChangelogEntryDto> = emptyList(),
)

@Serializable
data class JiraChangelogEntryDto(
    val id: String,
    val created: String? = null,
    val items: List<JiraChangelogItemDto> = emptyList(),
)

@Serializable
data class JiraChangelogItemDto(
    val field: String? = null,
    val fieldId: String? = null,
    val fromString: String? = null,
    @SerialName("toString") val toStatus: String? = null,
)

data class StatusChange(
    val id: Long,
    val created: String,
    val from: String,
    val to: String,
)

fun List<JiraChangelogEntryDto>.toStatusChanges(): List<StatusChange> =
    flatMap { entry ->
        val id = entry.id.toLongOrNull() ?: return@flatMap emptyList()
        entry.items
            .filter { it.field == "status" || it.fieldId == "status" }
            .map { StatusChange(id, entry.created.orEmpty(), it.fromString.orEmpty(), it.toStatus.orEmpty()) }
    }.sortedBy { it.id }

class ChangelogUnavailableException(key: String, status: String) :
    JiraException("Jira changelog for $key is unavailable: $status")
