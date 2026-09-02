package com.oleshchuk.teamties.integration

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.config.JiraConfig
import com.oleshchuk.teamties.integration.config.MatrixConfig
import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import com.oleshchuk.teamties.integration.model.Task
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApplicationTest {

    private val jiraConfig = JiraConfig("https://acme.atlassian.net", "olha@acme.com", "token")
    // matrix not configured -> module skips startup login
    private val matrixConfig = MatrixConfig("http://localhost:8008", "", "")
    private val appConfig = AppConfig(port = 0, jira = jiraConfig, matrix = matrixConfig)

    @Test
    fun `health endpoint reports status and config flags`() = testApplication {
        application { module(appConfig, jiraClient(emptySearch()), matrixBot()) }

        val body = client.get("/health").bodyAsText()

        assertTrue(body.contains("\"status\""))
        assertTrue(body.contains("\"jiraConfigured\""))
        assertTrue(body.contains("true")) // jira is configured
    }

    @Test
    fun `tasks endpoint returns mapped tasks from Jira`() = testApplication {
        val jira = jiraClient(
            respondJson(
                """
                {"issues":[
                  {"id":"10001","key":"PROJ-1","fields":{
                     "summary":"Fix login","status":{"name":"To Do"},
                     "assignee":{"displayName":"Olha"},"updated":"2026-06-16T10:00:00.000+0000"}}
                ]}
                """.trimIndent()
            )
        )
        application { module(appConfig, jira, matrixBot()) }

        val jsonClient = createClient {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        val response = jsonClient.get("/api/tasks?assignee=me")
        assertEquals(HttpStatusCode.OK, response.status)
        val tasks: List<Task> = response.body()

        assertEquals(1, tasks.size)
        assertEquals("PROJ-1", tasks[0].key)
        assertEquals("To Do", tasks[0].status)
        assertEquals("https://acme.atlassian.net/browse/PROJ-1", tasks[0].url)
    }

    // --- helpers ---

    private fun jiraClient(engine: MockEngine) = JiraClient(mockJsonClient(engine), jiraConfig)
    private fun matrixBot() = MatrixBotClient(mockJsonClient(emptySearch()), matrixConfig)

    private fun mockJsonClient(engine: MockEngine) = HttpClient(engine) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    private fun emptySearch() = respondJson("""{"issues":[]}""")

    private fun respondJson(json: String) = MockEngine {
        respond(
            content = json,
            status = HttpStatusCode.OK,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }
}
