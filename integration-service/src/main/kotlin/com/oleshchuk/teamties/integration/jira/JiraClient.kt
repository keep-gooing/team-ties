package com.oleshchuk.teamties.integration.jira

import com.oleshchuk.teamties.integration.config.JiraConfig
import com.oleshchuk.teamties.integration.model.Task
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.http.isSuccess
import java.util.Base64

/**
 * Client for the Jira Cloud REST API v3 (read + write).
 *
 * Authentication is HTTP Basic with `email:apiToken` (Jira Cloud convention).
 * Credentials come from [JiraConfig] (environment) — never hard-coded.
 */
class JiraClient(
    private val client: HttpClient,
    private val config: JiraConfig,
) {
    private val authHeader: String by lazy {
        val raw = "${config.email}:${config.token}"
        "Basic " + Base64.getEncoder().encodeToString(raw.toByteArray(Charsets.UTF_8))
    }

    /**
     * Returns the issues assigned to the authenticated user
     * (`JQL: assignee = currentUser()`), most recently updated first.
     */
    suspend fun getMyAssignedTasks(): List<Task> {
        requireConfigured()
        val response = client.get("${config.baseUrl}/rest/api/3/search/jql") {
            authorized()
            parameter("jql", "assignee = currentUser() ORDER BY updated DESC")
            parameter("fields", "summary,status,assignee,updated")
            parameter("maxResults", "50")
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira request failed: ${response.status}")
        }
        return response.body<JiraSearchResponse>().toTasks(config.baseUrl)
    }

    /**
     * Full-text search of issues (`JQL: text ~ "<query>"`), most recently
     * updated first.
     */
    suspend fun searchTasks(query: String): List<Task> {
        requireConfigured()
        val escaped = query.replace("\\", "\\\\").replace("\"", "\\\"")
        val response = client.get("${config.baseUrl}/rest/api/3/search/jql") {
            authorized()
            parameter("jql", "text ~ \"$escaped\" ORDER BY updated DESC")
            parameter("fields", "summary,status,assignee,updated")
            parameter("maxResults", "20")
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira search failed: ${response.status}")
        }
        return response.body<JiraSearchResponse>().toTasks(config.baseUrl)
    }

    /** Fetches a single issue by [key] and maps it to [Task]. */
    suspend fun getIssue(key: String): Task {
        requireConfigured()
        val response = client.get("${config.baseUrl}/rest/api/3/issue/${key.encodeURLPathPart()}") {
            authorized()
            parameter("fields", "summary,status,assignee,updated")
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira get issue $key failed: ${response.status}")
        }
        return response.body<JiraIssueDto>().toTask(config.baseUrl)
    }

    /**
     * Creates a new issue in the configured project and returns it as a [Task].
     */
    suspend fun createIssue(summary: String, description: String? = null): Task {
        requireConfigured()
        require(config.projectKey.isNotBlank()) { "Jira project key is not configured (set JIRA_PROJECT_KEY)" }

        val response = client.post("${config.baseUrl}/rest/api/3/issue") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(buildCreateIssueBody(config.projectKey, summary, description))
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira create issue failed: ${response.status}")
        }
        val created = response.body<JiraCreatedIssueDto>()
        return getIssue(created.key)
    }

    /** Lists the workflow transitions available for [key]. */
    suspend fun getTransitions(key: String): List<JiraTransitionDto> {
        requireConfigured()
        val response = client.get("${config.baseUrl}/rest/api/3/issue/${key.encodeURLPathPart()}/transitions") {
            authorized()
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira get transitions for $key failed: ${response.status}")
        }
        return response.body<JiraTransitionsResponse>().transitions
    }

    /**
     * Transitions issue [key] to the target status named [targetStatus]
     * (matched against either the transition name or the destination status
     * name, case-insensitively). Returns the updated [Task].
     */
    suspend fun transitionIssue(key: String, targetStatus: String): Task {
        requireConfigured()
        val transition = getTransitions(key).firstOrNull {
            it.to?.name.equals(targetStatus, ignoreCase = true) ||
                it.name.equals(targetStatus, ignoreCase = true)
        } ?: throw JiraException("No transition to status '$targetStatus' for $key")

        val response = client.post("${config.baseUrl}/rest/api/3/issue/${key.encodeURLPathPart()}/transitions") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(buildTransitionBody(transition.id))
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira transition for $key failed: ${response.status}")
        }
        return getIssue(key)
    }

    private fun io.ktor.client.request.HttpRequestBuilder.authorized() {
        header(HttpHeaders.Authorization, authHeader)
        header(HttpHeaders.Accept, "application/json")
    }

    private fun requireConfigured() {
        require(config.isConfigured) { "Jira is not configured (set JIRA_BASE_URL, JIRA_EMAIL, JIRA_TOKEN)" }
    }
}

class JiraException(message: String) : RuntimeException(message)
