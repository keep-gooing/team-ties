package com.oleshchuk.teamties.integration

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.config.JiraConfig
import com.oleshchuk.teamties.integration.config.MatrixConfig
import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import io.ktor.client.HttpClient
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
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApplicationSearchTest {

    private val jiraConfig = JiraConfig("https://acme.atlassian.net", "olha@acme.com", "token", "PROJ")
    private val matrixConfig = MatrixConfig("http://localhost:8008", "collabbot", "password123")
    private val appConfig = AppConfig(port = 0, jira = jiraConfig, matrix = matrixConfig)

    @Test
    fun `search returns tasks from Jira and messages from Matrix`() = testApplication {
        application {
            module(appConfig, jiraClient(), matrixBotClient())
        }

        val body = client.get("/api/search?q=login").bodyAsText()

        assertTrue(body.contains("\"TASK\""), "expected a TASK result: $body")
        assertTrue(body.contains("PROJ-1"))
        assertTrue(body.contains("\"MESSAGE\""), "expected a MESSAGE result: $body")
        assertTrue(body.contains("login broke"))
    }

    @Test
    fun `search without q returns 400`() = testApplication {
        application { module(appConfig, jiraClient(), matrixBotClient()) }
        assertEquals(HttpStatusCode.BadRequest, client.get("/api/search").status)
    }

    @Test
    fun `search by Jira key puts the exact task first`() = testApplication {
        application { module(appConfig, keyAwareJiraClient(issueExists = true), matrixBotClient()) }

        val tasks = taskIds(client.get("/api/search?q=PROJ-7").bodyAsText())

        assertEquals(listOf("PROJ-7", "PROJ-1"), tasks)
    }

    @Test
    fun `search by unknown Jira key returns text search results`() = testApplication {
        application { module(appConfig, keyAwareJiraClient(issueExists = false), matrixBotClient()) }

        val tasks = taskIds(client.get("/api/search?q=PROJ-7").bodyAsText())

        assertEquals(listOf("PROJ-1"), tasks)
    }

    private fun taskIds(body: String): List<String> =
        Json.parseToJsonElement(body).jsonObject.getValue("results").jsonArray
            .map { it.jsonObject }
            .filter { it.getValue("type").jsonPrimitive.content == "TASK" }
            .map { it.getValue("id").jsonPrimitive.content }

    private fun keyAwareJiraClient(issueExists: Boolean): JiraClient {
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            when {
                path.endsWith("/issue/PROJ-7") && issueExists -> respondJson(
                    """
                    {"id":"7","key":"PROJ-7","fields":{
                      "summary":"Prepare release","status":{"name":"In Progress"},
                      "assignee":{"displayName":"Olha"},"updated":"2026-10-16T10:00:00.000+0000"}}
                    """.trimIndent()
                )
                path.endsWith("/issue/PROJ-7") -> respond(
                    content = """{"errorMessages":["Issue does not exist"]}""",
                    status = HttpStatusCode.NotFound,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
                else -> respondJson(
                    """
                    {"issues":[{"id":"1","key":"PROJ-1","fields":{
                      "summary":"Mentions PROJ-7","status":{"name":"To Do"},
                      "assignee":{"displayName":"Olha"},"updated":"2026-10-16T10:00:00.000+0000"}}]}
                    """.trimIndent()
                )
            }
        }
        return JiraClient(jsonClient(engine), jiraConfig)
    }

    private fun jiraClient(): JiraClient {
        val engine = MockEngine {
            respondJson(
                """
                {"issues":[{"id":"1","key":"PROJ-1","fields":{
                  "summary":"Fix login","status":{"name":"To Do"},
                  "assignee":{"displayName":"Olha"},"updated":"2026-10-16T10:00:00.000+0000"}}]}
                """.trimIndent()
            )
        }
        return JiraClient(jsonClient(engine), jiraConfig)
    }

    private fun matrixBotClient(): MatrixBotClient {
        val engine = MockEngine { request ->
            val url = request.url.toString()
            when {
                url.endsWith("/login") -> respondJson(
                    """{"user_id":"@collabbot:localhost","access_token":"tok","device_id":"d"}"""
                )
                url.contains("/search") -> respondJson(
                    """
                    {"search_categories":{"room_events":{"results":[
                      {"result":{"event_id":"evt1","room_id":"!room:localhost",
                        "sender":"@alice:localhost","content":{"body":"login broke again"}}}
                    ]}}}
                    """.trimIndent()
                )
                else -> respondJson("{}")
            }
        }
        return MatrixBotClient(jsonClient(engine), matrixConfig)
    }

    private fun jsonClient(engine: MockEngine) = HttpClient(engine) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true; encodeDefaults = true }) }
    }
}

private fun io.ktor.client.engine.mock.MockRequestHandleScope.respondJson(json: String) =
    respond(
        content = json,
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )
