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
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import com.oleshchuk.teamties.integration.links.TaskRoomRepository
import com.oleshchuk.teamties.integration.polling.StatusPoller
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.nio.file.Files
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
    private val matrixConfig = MatrixConfig("http://localhost:8008", "", "")
    private val appConfig = AppConfig(port = 0, jira = jiraConfig, matrix = matrixConfig)

    @Test
    fun `health endpoint reports status and config flags`() = testApplication {
        application { module(appConfig, jiraClient(emptySearch()), matrixBot()) }

        val body = client.get("/health").bodyAsText()

        assertTrue(body.contains("\"status\""))
        assertTrue(body.contains("\"jiraConfigured\""))
        assertTrue(body.contains("true"))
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

    @Test
    fun `status changed in the app is announced by the poller in the linked room`() = testApplication {
        val links = TaskRoomRepository(Files.createTempFile("links", ".json"))
        links.link("PROJ-1", "!room:localhost", "To Do")
        val jira = mockk<JiraClient>(relaxed = true)
        val bot = mockk<MatrixBotClient>(relaxed = true)
        val moved = Task(
            id = "1", key = "PROJ-1", title = "Fix login", status = "In Progress",
            assignee = null, url = "https://acme.atlassian.net/browse/PROJ-1", updatedAt = "",
        )
        coEvery { jira.transitionIssue("PROJ-1", "In Progress") } returns moved
        coEvery { jira.getIssue("PROJ-1") } returns moved
        application { module(appConfig, jira, bot, links) }

        val response = client.post("/api/tasks/PROJ-1/transition") {
            contentType(ContentType.Application.Json)
            setBody("""{"status":"In Progress"}""")
        }
        StatusPoller(jira, bot, links, intervalSeconds = 60).pollOnce()

        assertEquals(HttpStatusCode.OK, response.status)
        coVerify(exactly = 1) {
            bot.sendMessage(eq("!room:localhost"), match { it.contains("PROJ-1") && it.contains("In Progress") })
        }
        assertEquals("In Progress", links.find("PROJ-1")?.lastStatus)
    }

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
