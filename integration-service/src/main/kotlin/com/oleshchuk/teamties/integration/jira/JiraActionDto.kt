package com.oleshchuk.teamties.integration.jira

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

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

@Serializable
data class JiraMyselfDto(
    val accountId: String,
)

@Serializable
data class JiraCommentsResponse(
    val comments: List<JiraCommentDto> = emptyList(),
)

@Serializable
data class JiraCommentDto(
    val id: String,
    val author: JiraUserDto? = null,
    val body: JsonElement? = null,
    val created: String? = null,
)
