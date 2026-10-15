package com.oleshchuk.teamties.integration.jira

import com.oleshchuk.teamties.integration.config.JiraConfig
import com.oleshchuk.teamties.integration.model.Task
import com.oleshchuk.teamties.integration.model.TaskWarnings
import com.oleshchuk.teamties.integration.model.TaskComment
import com.oleshchuk.teamties.integration.model.TaskDetails
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.http.isSuccess
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.slf4j.LoggerFactory
import java.util.Base64

class JiraClient(
    private val client: HttpClient,
    private val config: JiraConfig,
) {
    @Volatile
    private var cachedAccountId: String? = null

    private val authHeader: String by lazy {
        val raw = "${config.email}:${config.token}"
        "Basic " + Base64.getEncoder().encodeToString(raw.toByteArray(Charsets.UTF_8))
    }

    suspend fun getMyAssignedTasks(): List<Task> {
        requireConfigured()
        val response = client.get("${config.baseUrl}/rest/api/3/search/jql") {
            authorized()
            parameter("jql", "assignee = currentUser() ORDER BY updated DESC")
            parameter("fields", LIST_FIELDS)
            parameter("maxResults", "50")
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira request failed: ${response.status}")
        }
        return response.body<JiraSearchResponse>().toTasks(config.baseUrl)
    }

    suspend fun searchTasks(query: String): List<Task> {
        requireConfigured()
        val escaped = query.replace("\\", "\\\\").replace("\"", "\\\"")
        val response = client.get("${config.baseUrl}/rest/api/3/search/jql") {
            authorized()
            parameter("jql", "text ~ \"$escaped\" ORDER BY updated DESC")
            parameter("fields", LIST_FIELDS)
            parameter("maxResults", "20")
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira search failed: ${response.status}")
        }
        return response.body<JiraSearchResponse>().toTasks(config.baseUrl)
    }

    suspend fun getIssue(key: String): Task {
        requireConfigured()
        val response = client.get("${config.baseUrl}/rest/api/3/issue/${key.encodeURLPathPart()}") {
            authorized()
            parameter("fields", LIST_FIELDS)
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira get issue $key failed: ${response.status}")
        }
        return response.body<JiraIssueDto>().toTask(config.baseUrl)
    }

    suspend fun getStatusChangelog(key: String): List<StatusChange> {
        requireConfigured()
        val entries = mutableListOf<JiraChangelogEntryDto>()
        var startAt = 0
        while (true) {
            val response = client.get("${config.baseUrl}/rest/api/3/issue/${key.encodeURLPathPart()}/changelog") {
                authorized()
                parameter("startAt", startAt.toString())
                parameter("maxResults", CHANGELOG_PAGE_SIZE.toString())
            }
            if (!response.status.isSuccess()) {
                throw ChangelogUnavailableException(key, response.status.toString())
            }
            val page = response.body<JiraChangelogPageDto>()
            entries += page.values
            startAt = page.startAt + page.values.size
            val last = page.isLast ?: (page.total?.let { startAt >= it } ?: true)
            if (last || page.values.isEmpty()) break
        }
        return entries.toStatusChanges()
    }

    fun browseUrl(key: String): String = "${config.baseUrl.trimEnd('/')}/browse/$key"

    suspend fun getIssueDetails(key: String, roomId: String? = null): TaskDetails = coroutineScope {
        requireConfigured()
        val issue = async {
            val response = client.get("${config.baseUrl}/rest/api/3/issue/${key.encodeURLPathPart()}") {
                authorized()
                parameter("fields", DETAILS_FIELDS)
            }
            if (response.status == HttpStatusCode.NotFound) throw IssueNotFoundException(key)
            if (!response.status.isSuccess()) {
                throw JiraException("Jira get issue $key failed: ${response.status}")
            }
            response.body<JiraIssueDto>()
        }
        val transitions = async { getTransitions(key) }
        val comments = async { getComments(key) }
        issue.await().toTaskDetails(config.baseUrl, transitions.await(), comments.await(), roomId)
    }

    suspend fun getComments(key: String): List<JiraCommentDto> {
        requireConfigured()
        val response = client.get("${config.baseUrl}/rest/api/3/issue/${key.encodeURLPathPart()}/comment") {
            authorized()
            parameter("orderBy", "created")
            parameter("maxResults", "100")
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira get comments for $key failed: ${response.status}")
        }
        return response.body<JiraCommentsResponse>().comments
    }

    suspend fun addComment(key: String, text: String): TaskComment {
        requireConfigured()
        val response = client.post("${config.baseUrl}/rest/api/3/issue/${key.encodeURLPathPart()}/comment") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(buildCommentBody(text))
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira add comment to $key failed: ${response.status}")
        }
        return response.body<JiraCommentDto>().toTaskComment()
    }

    suspend fun createIssue(
        summary: String,
        description: String? = null,
        priority: String? = null,
        dueDate: String? = null,
        assignToMe: Boolean = true,
    ): Task {
        requireConfigured()
        require(config.projectKey.isNotBlank()) { "Jira project key is not configured (set JIRA_PROJECT_KEY)" }

        val assignee = if (assignToMe) runCatching { currentAccountId() }.getOrNull() else null
        suspend fun post(withExtras: Boolean) = client.post("${config.baseUrl}/rest/api/3/issue") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(
                buildCreateIssueBody(
                    projectKey = config.projectKey,
                    summary = summary,
                    description = description,
                    assigneeAccountId = assignee,
                    priority = priority.takeIf { withExtras },
                    dueDate = dueDate.takeIf { withExtras },
                )
            )
        }

        val hasExtras = !priority.isNullOrBlank() || !dueDate.isNullOrBlank()
        var response = post(withExtras = true)
        var extrasDropped = false
        if (response.status == HttpStatusCode.BadRequest && hasExtras) {
            extrasDropped = true
            log.warn("Jira rejected priority/due date for a new issue ({}); retrying without them", response.bodyAsText())
            response = post(withExtras = false)
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira create issue failed: ${response.status}")
        }
        val created = response.body<JiraCreatedIssueDto>()
        val issue = getIssue(created.key)
        return if (extrasDropped) issue.copy(warnings = listOf(TaskWarnings.EXTRAS_DROPPED)) else issue
    }

    suspend fun currentAccountId(): String {
        cachedAccountId?.let { return it }
        requireConfigured()
        val response = client.get("${config.baseUrl}/rest/api/3/myself") { authorized() }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira get current user failed: ${response.status}")
        }
        return response.body<JiraMyselfDto>().accountId.also { cachedAccountId = it }
    }

    suspend fun projectExists(key: String): Boolean {
        requireConfigured()
        val response = client.get("${config.baseUrl}/rest/api/3/project/${key.encodeURLPathPart()}") {
            authorized()
        }
        return when {
            response.status.isSuccess() -> true
            response.status == HttpStatusCode.NotFound -> false
            else -> throw JiraException("Jira get project $key failed: ${response.status}")
        }
    }

    suspend fun createProject(key: String, name: String) {
        requireConfigured()
        val response = client.post("${config.baseUrl}/rest/api/3/project") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(buildCreateProjectBody(key, name, leadAccountId = currentAccountId()))
        }
        if (!response.status.isSuccess()) {
            throw JiraException("Jira create project $key failed: ${response.status} ${response.bodyAsText()}")
        }
    }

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

    suspend fun transitionIssue(key: String, targetStatus: String): Task {
        requireConfigured()
        val transition = selectTransition(getTransitions(key), targetStatus)
            ?: throw JiraException("No transition to status '$targetStatus' for $key")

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

private val log = LoggerFactory.getLogger(JiraClient::class.java)

private const val CHANGELOG_PAGE_SIZE = 100

private const val LIST_FIELDS = "summary,status,assignee,updated,priority,duedate"

private const val DETAILS_FIELDS = "$LIST_FIELDS,description,created,reporter"

open class JiraException(message: String) : RuntimeException(message)

class IssueNotFoundException(key: String) : JiraException("Task $key not found")
