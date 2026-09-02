package com.oleshchuk.teamties.integration.jira

import com.oleshchuk.teamties.integration.model.Task

/**
 * Maps a raw Jira issue DTO into the internal [Task] model.
 *
 * @param jiraBaseUrl Jira instance base URL, used to build the browse link
 *   (e.g. `https://acme.atlassian.net` -> `.../browse/PROJ-1`).
 */
fun JiraIssueDto.toTask(jiraBaseUrl: String): Task = Task(
    id = id,
    key = key,
    title = fields.summary?.takeIf { it.isNotBlank() } ?: "(no summary)",
    status = fields.status?.name ?: "Unknown",
    assignee = fields.assignee?.displayName ?: fields.assignee?.emailAddress,
    url = "${jiraBaseUrl.trimEnd('/')}/browse/$key",
    updatedAt = fields.updated ?: "",
)

fun JiraSearchResponse.toTasks(jiraBaseUrl: String): List<Task> =
    issues.map { it.toTask(jiraBaseUrl) }
