package com.oleshchuk.teamties.integration.jira

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class JiraSearchResponse(
    val issues: List<JiraIssueDto> = emptyList(),
)

@Serializable
data class JiraIssueDto(
    val id: String,
    val key: String,
    val fields: JiraFieldsDto,
)

@Serializable
data class JiraFieldsDto(
    val summary: String? = null,
    val status: JiraStatusDto? = null,
    val assignee: JiraUserDto? = null,
    val updated: String? = null,
    val priority: JiraPriorityDto? = null,
    val duedate: String? = null,
    val created: String? = null,
    val reporter: JiraUserDto? = null,
    val description: JsonElement? = null,
)

@Serializable
data class JiraPriorityDto(
    val name: String? = null,
)

@Serializable
data class JiraStatusDto(
    val name: String? = null,
    val statusCategory: JiraStatusCategoryDto? = null,
)

@Serializable
data class JiraUserDto(
    val displayName: String? = null,
    val emailAddress: String? = null,
)

@Serializable
data class JiraStatusCategoryDto(
    val key: String? = null,
)
