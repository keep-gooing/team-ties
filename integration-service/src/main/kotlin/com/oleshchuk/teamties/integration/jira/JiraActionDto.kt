package com.oleshchuk.teamties.integration.jira

import kotlinx.serialization.Serializable

/** DTOs for Jira write operations (create issue, transitions). */

@Serializable
data class JiraCreatedIssueDto(
    val id: String,
    val key: String,
)

@Serializable
data class JiraTransitionsResponse(
    val transitions: List<JiraTransitionDto> = emptyList(),
)

@Serializable
data class JiraTransitionDto(
    val id: String,
    val name: String? = null,
    val to: JiraStatusDto? = null,
)
