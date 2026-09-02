package com.oleshchuk.teamties.integration.jira

import com.oleshchuk.teamties.integration.config.JiraConfig
import com.oleshchuk.teamties.integration.model.Task
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import java.util.Base64

/**
 * Read-only client for the Jira Cloud REST API v3.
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
        require(config.isConfigured) { "Jira is not configured (set JIRA_BASE_URL, JIRA_EMAIL, JIRA_TOKEN)" }

        val response = client.get("${config.baseUrl}/rest/api/3/search/jql") {
            header(HttpHeaders.Authorization, authHeader)
            header(HttpHeaders.Accept, "application/json")
            parameter("jql", "assignee = currentUser() ORDER BY updated DESC")
            parameter("fields", "summary,status,assignee,updated")
            parameter("maxResults", "50")
        }

        if (!response.status.isSuccess()) {
            throw JiraException("Jira request failed: ${response.status}")
        }

        return response.body<JiraSearchResponse>().toTasks(config.baseUrl)
    }
}

class JiraException(message: String) : RuntimeException(message)
