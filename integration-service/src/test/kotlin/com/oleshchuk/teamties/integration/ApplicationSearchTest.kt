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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Integration test of `GET /api/search`: the route aggregates results from a
 * mocked Jira and a mocked Matrix homeserver into one unified response.
 */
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

        // Jira task contribution
        assertTrue(body.contains("\"TASK\""), "expected a TASK result: $body")
        assertTrue(body.contains("PROJ-1"))
        // Matrix message contribution
        assertTrue(body.contains("\"MESSAGE\""), "expected a MESSAGE result: $body")
        assertTrue(body.contains("login broke"))
    }

    @Test
    fun `search without q returns 400`() = testApplication {
        application { module(appConfig, jiraClient(), matrixBotClient()) }
        assertEquals(HttpStatusCode.BadRequest, client.get("/api/search").status)
    }

    // --- mocks ---

    private fun jiraClient(): JiraClient {
        val engine = MockEngine {
            respondJson(
                """
                {"issues":[{"id":"1","key":"PROJ-1","fields":{
                  "summary":"Fix login","status":{"name":"To Do"},
                  "assignee":{"displayName":"Olha"},"updated":"2026-06-16T10:00:00.000+0000"}}]}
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
