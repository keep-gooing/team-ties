package com.oleshchuk.teamties.integration

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.config.JiraConfig
import com.oleshchuk.teamties.integration.config.MatrixConfig
import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.jira.StatusChange
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import com.oleshchuk.teamties.integration.model.Task
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.request.HttpRequestData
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
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import com.oleshchuk.teamties.integration.model.TaskWarnings
import java.util.Collections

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
                     "assignee":{"displayName":"Olha"},"updated":"2026-10-16T10:00:00.000+0000"}}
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
        coEvery { jira.getStatusChangelog("PROJ-1") } returns listOf(
            StatusChange(10001, "2026-12-05T10:00:00.000+0000", "To Do", "In Progress"),
        )
        coEvery { bot.canJoin("!room:localhost") } returns true
        application { module(appConfig, jira, bot, links) }

        val response = client.post("/api/tasks/PROJ-1/transition") {
            contentType(ContentType.Application.Json)
            setBody("""{"status":"In Progress"}""")
        }
        StatusPoller(jira, bot, links, intervalSeconds = 60).pollOnce()

        assertEquals(HttpStatusCode.OK, response.status)
        coVerify(exactly = 1) {
            bot.sendMessage(eq("!room:localhost"), match { it.startsWith("🔔 PROJ-1: To Do → In Progress") })
        }
        assertEquals("In Progress", links.find("PROJ-1")?.lastStatus)
        assertEquals(10001L, links.find("PROJ-1")?.lastChangelogId)
    }

    @Test
    fun `task for a room the bot is invited to is announced there`() = testApplication {
        val calls = Collections.synchronizedList(mutableListOf<String>())
        val links = TaskRoomRepository(Files.createTempFile("links", ".json"))
        application {
            module(configuredApp, createdTaskJira(), matrixBotFor(calls, invitedTo = INVITED_ROOM), links)
        }

        val response = createTask(INVITED_ROOM)

        assertEquals(HttpStatusCode.Created, response.status)
        assertTrue(calls.any { it.contains("/join/") })
        assertTrue(calls.any { it.contains("/send/m.room.message/") })
        assertFalse(response.bodyAsText().contains(TaskWarnings.CHAT_SYNC_UNAVAILABLE))
        assertEquals(INVITED_ROOM, links.find("PROJ-7")?.roomId)
    }

    @Test
    fun `task for a room without an invite is not announced and warns`() = testApplication {
        val calls = Collections.synchronizedList(mutableListOf<String>())
        val links = TaskRoomRepository(Files.createTempFile("links", ".json"))
        application {
            module(configuredApp, createdTaskJira(), matrixBotFor(calls, invitedTo = INVITED_ROOM), links)
        }

        val response = createTask(PUBLIC_ROOM)

        assertEquals(HttpStatusCode.Created, response.status)
        assertFalse(calls.any { it.contains("/join/") })
        assertFalse(calls.any { it.contains("/send/") })
        assertTrue(response.bodyAsText().contains(TaskWarnings.CHAT_SYNC_UNAVAILABLE))
        assertEquals(PUBLIC_ROOM, links.find("PROJ-7")?.roomId)
    }

    @Test
    fun `status changes made right after task creation are all announced`() = testApplication {
        val links = TaskRoomRepository(Files.createTempFile("links", ".json"))
        val jira = createdTaskJira()
        val bot = mockk<MatrixBotClient>(relaxed = true)
        coEvery { bot.canJoin(any()) } returns true
        application { module(configuredApp, jira, bot, links) }

        createTask(INVITED_ROOM)
        assertEquals(0L, links.find("PROJ-7")?.lastChangelogId)

        coEvery { jira.getStatusChangelog("PROJ-7") } returns listOf(
            StatusChange(20001, "2026-12-05T10:00:00.000+0000", "To Do", "In Progress"),
            StatusChange(20002, "2026-12-05T10:00:30.000+0000", "In Progress", "Done"),
        )
        StatusPoller(jira, bot, links, intervalSeconds = 60).pollOnce()

        coVerify(exactly = 1) {
            bot.sendMessage(
                eq(INVITED_ROOM),
                match { "PROJ-7: To Do → In Progress" in it && "PROJ-7: In Progress → Done" in it },
            )
        }
        assertEquals(20002L, links.find("PROJ-7")?.lastChangelogId)
    }

    @Test
    fun `link marker skips transitions already in the changelog at creation`() = testApplication {
        val links = TaskRoomRepository(Files.createTempFile("links", ".json"))
        val jira = createdTaskJira()
        coEvery { jira.getStatusChangelog("PROJ-7") } returns listOf(
            StatusChange(20001, "2026-12-05T10:00:00.000+0000", "Backlog", "To Do"),
        )
        application { module(configuredApp, jira, mockk(relaxed = true), links) }

        createTask(INVITED_ROOM)

        assertEquals(20001L, links.find("PROJ-7")?.lastChangelogId)
    }

    private val configuredApp = appConfig.copy(matrix = MatrixConfig("http://localhost:8008", "collabbot", "secret"))

    private suspend fun io.ktor.server.testing.ApplicationTestBuilder.createTask(roomId: String) =
        client.post("/api/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"roomId":"$roomId","summary":"Prepare demo"}""")
        }

    private fun createdTaskJira(): JiraClient {
        val jira = mockk<JiraClient>(relaxed = true)
        coEvery { jira.createIssue(any(), any(), any(), any(), any()) } returns Task(
            id = "7", key = "PROJ-7", title = "Prepare demo", status = "To Do",
            assignee = null, url = "https://acme.atlassian.net/browse/PROJ-7", updatedAt = "",
        )
        return jira
    }

    private fun matrixBotFor(calls: MutableList<String>, invitedTo: String) = MatrixBotClient(
        mockJsonClient(MockEngine { request ->
            calls += request.url.encodedPath
            matrixResponse(request, invitedTo)
        }),
        configuredApp.matrix,
    )

    private fun MockRequestHandleScope.matrixResponse(request: HttpRequestData, invitedTo: String) =
        respond(
            content = when {
                request.url.encodedPath.endsWith("/login") -> """{"user_id":"@collabbot:localhost","access_token":"t"}"""
                request.url.encodedPath.endsWith("/joined_rooms") -> """{"joined_rooms":[]}"""
                request.url.encodedPath.endsWith("/sync") -> """{"rooms":{"invite":{"$invitedTo":{}}}}"""
                request.url.encodedPath.contains("/join/") -> """{"room_id":"$invitedTo"}"""
                else -> """{"event_id":"${'$'}e1"}"""
            },
            status = HttpStatusCode.OK,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )

    private fun jiraClient(engine: MockEngine) = JiraClient(mockJsonClient(engine), jiraConfig)
    private fun matrixBot() = MatrixBotClient(mockJsonClient(emptySearch()), matrixConfig)

    private fun mockJsonClient(engine: MockEngine) = HttpClient(engine) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    private fun emptySearch() = respondJson("""{"issues":[]}""")

    private companion object {
        const val INVITED_ROOM = "!team:localhost"
        const val PUBLIC_ROOM = "!lobby:localhost"
    }

    private fun respondJson(json: String) = MockEngine {
        respond(
            content = json,
            status = HttpStatusCode.OK,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }
}
