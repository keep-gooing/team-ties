package com.oleshchuk.teamties.integration.jira

import kotlinx.serialization.Serializable

/** Wire-format DTOs for the Jira Cloud REST API v3 issue-search response. */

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
)

@Serializable
data class JiraStatusDto(
    val name: String? = null,
)

@Serializable
data class JiraUserDto(
    val displayName: String? = null,
    val emailAddress: String? = null,
)
