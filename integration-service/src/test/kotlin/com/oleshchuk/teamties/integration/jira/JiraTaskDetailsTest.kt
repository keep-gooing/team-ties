package com.oleshchuk.teamties.integration.jira

import com.oleshchuk.teamties.integration.model.TaskWarnings
import com.oleshchuk.teamties.integration.config.JiraConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JiraTaskDetailsTest {

    private val config = JiraConfig("https://acme.atlassian.net", "olha@acme.com", "token", projectKey = "MSG")

    @Test
    fun `flattens ADF paragraphs, breaks and mentions to plain text`() {
        val adf = Json.parseToJsonElement(
            """
            {"type":"doc","version":1,"content":[
              {"type":"paragraph","content":[
                {"type":"text","text":"Ping "},
                {"type":"mention","attrs":{"text":"@Bob"}},
                {"type":"hardBreak"},
                {"type":"text","text":"line two","marks":[{"type":"strong"}]}
              ]},
              {"type":"bulletList","content":[
                {"type":"listItem","content":[{"type":"paragraph","content":[{"type":"text","text":"item"}]}]}
              ]}
            ]}
            """.trimIndent()
        )

        assertEquals("Ping @Bob\nline two\nitem", adfToPlainText(adf))
    }

    @Test
    fun `plain string description is returned as is and null stays null`() {
        assertEquals("legacy", adfToPlainText(JsonPrimitive("legacy")))
        assertNull(adfToPlainText(null))
    }

    @Test
    fun `create body carries priority and due date only when given`() {
        val full = buildCreateIssueBody("MSG", "Summary", priority = "High", dueDate = "2026-10-20")
            .getValue("fields").jsonObject
        assertEquals("High", full.getValue("priority").jsonObject.getValue("name").jsonPrimitive.content)
        assertEquals("2026-10-20", full.getValue("duedate").jsonPrimitive.content)

        val bare = buildCreateIssueBody("MSG", "Summary").getValue("fields").jsonObject
        assertFalse("priority" in bare)
        assertFalse("duedate" in bare)
    }

    @Test
    fun `comment body is ADF with one paragraph per line`() {
        val body = buildCommentBody("first\n\nsecond").getValue("body").jsonObject
        assertEquals(2, (body.getValue("content") as kotlinx.serialization.json.JsonArray).size)
    }

    @Test
    fun `details combine issue, transitions and comments`() = runBlocking {
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            val json = when {
                path.endsWith("/transitions") ->
                    """{"transitions":[{"id":"21","name":"Start","to":{"name":"In Progress"}}]}"""
                path.endsWith("/comment") ->
                    """{"comments":[{"id":"1","author":{"displayName":"Bob"},
                       "body":{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"On it"}]}]},
                       "created":"2026-10-14T09:00:00.000+0000"}]}"""
                else ->
                    """{"id":"10001","key":"MSG-1","fields":{"summary":"Fix login","status":{"name":"To Do"},
                       "priority":{"name":"High"},"duedate":"2026-10-20","created":"2026-10-13T09:00:00.000+0000",
                       "reporter":{"displayName":"Olha"},
                       "description":{"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"Steps"}]}]}}}"""
            }
            respond(json, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }

        val details = JiraClient(jsonClient(engine), config).getIssueDetails("MSG-1", roomId = "!room")

        assertEquals("MSG-1", details.task.key)
        assertEquals("High", details.task.priority)
        assertEquals("2026-10-20", details.task.dueDate)
        assertEquals("Steps", details.description)
        assertEquals("Olha", details.reporter)
        assertEquals("!room", details.roomId)
        assertEquals("In Progress", details.transitions.single().toStatus)
        assertEquals("On it", details.comments.single().body)
        assertEquals("Bob", details.comments.single().author)
    }

    @Test
    fun `create retries without priority and due date when Jira rejects them`() = runBlocking {
        val createBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            when {
                path.endsWith("/myself") -> ok("""{"accountId":"acc-1"}""")
                request.method == HttpMethod.Post && path.endsWith("/issue") -> {
                    val body = (request.body as TextContent).text
                    createBodies += body
                    if ("priority" in body) {
                        respond("""{"errors":{"priority":"not on screen"}}""", HttpStatusCode.BadRequest)
                    } else {
                        ok("""{"id":"10002","key":"MSG-2"}""")
                    }
                }
                else -> ok("""{"id":"10002","key":"MSG-2","fields":{"summary":"New","status":{"name":"To Do"}}}""")
            }
        }

        val task = JiraClient(jsonClient(engine), config)
            .createIssue("New", priority = "High", dueDate = "2026-10-20")

        assertEquals("MSG-2", task.key)
        assertEquals(listOf(TaskWarnings.EXTRAS_DROPPED), task.warnings)
        assertEquals(2, createBodies.size)
        assertTrue("priority" in createBodies[0])
        assertFalse("duedate" in createBodies[1])
    }

    @Test
    fun `create leaves the issue unassigned when assignToMe is false`() = runBlocking {
        val createBodies = mutableListOf<String>()
        var myselfRequested = false
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            when {
                path.endsWith("/myself") -> {
                    myselfRequested = true
                    ok("""{"accountId":"acc-1"}""")
                }
                request.method == HttpMethod.Post && path.endsWith("/issue") -> {
                    createBodies += (request.body as TextContent).text
                    ok("""{"id":"10003","key":"MSG-3"}""")
                }
                else -> ok("""{"id":"10003","key":"MSG-3","fields":{"summary":"New","status":{"name":"To Do"}}}""")
            }
        }

        JiraClient(jsonClient(engine), config).createIssue("New", assignToMe = false)

        assertFalse(myselfRequested)
        assertFalse("assignee" in createBodies.single())
    }

    private fun io.ktor.client.engine.mock.MockRequestHandleScope.ok(json: String) =
        respond(json, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))

    private fun jsonClient(engine: MockEngine) = HttpClient(engine) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
}
