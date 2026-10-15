package com.oleshchuk.teamties.integration.jira

import com.oleshchuk.teamties.integration.config.JiraConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class JiraChangelogTest {

    private val config = JiraConfig("https://acme.atlassian.net", "olha@acme.com", "token", projectKey = "MSG")

    @Test
    fun `reads every changelog page and keeps only status items in order`() = runBlocking<Unit> {
        val requested = mutableListOf<String?>()
        val engine = MockEngine { request ->
            assertEquals("/rest/api/3/issue/MSG-1/changelog", request.url.encodedPath)
            val startAt = request.url.parameters["startAt"]
            requested += startAt
            when (startAt) {
                "0" -> ok(
                    """{"startAt":0,"maxResults":2,"total":3,"isLast":false,"values":[
                      {"id":"100","created":"2026-12-05T10:00:00.000+0000","items":[
                        {"field":"assignee","fromString":null,"toString":"Olha"}]},
                      {"id":"101","created":"2026-12-05T10:00:20.000+0000","items":[
                        {"field":"status","fieldId":"status","fromString":"Backlog","toString":"In Progress"}]}
                    ]}"""
                )
                else -> ok(
                    """{"startAt":2,"maxResults":2,"total":3,"isLast":true,"values":[
                      {"id":"102","created":"2026-12-05T10:00:40.000+0000","items":[
                        {"field":"resolution","toString":"Done"},
                        {"field":"status","fieldId":"status","fromString":"In Progress","toString":"Done"}]}
                    ]}"""
                )
            }
        }

        val changes = JiraClient(jsonClient(engine), config).getStatusChangelog("MSG-1")

        assertEquals(listOf<String?>("0", "2"), requested)
        assertEquals(
            listOf(
                StatusChange(101, "2026-12-05T10:00:20.000+0000", "Backlog", "In Progress"),
                StatusChange(102, "2026-12-05T10:00:40.000+0000", "In Progress", "Done"),
            ),
            changes,
        )
    }

    @Test
    fun `stops paging by total when isLast is absent`() = runBlocking<Unit> {
        var calls = 0
        val engine = MockEngine {
            calls++
            ok("""{"startAt":0,"maxResults":100,"total":1,"values":[
                {"id":"7","items":[{"field":"status","fromString":"To Do","toString":"Done"}]}]}""")
        }

        val changes = JiraClient(jsonClient(engine), config).getStatusChangelog("MSG-1")

        assertEquals(1, calls)
        assertEquals("Done", changes.single().to)
    }

    @Test
    fun `forbidden changelog raises ChangelogUnavailableException`() {
        val engine = MockEngine { respond("", HttpStatusCode.Forbidden) }

        assertFailsWith<ChangelogUnavailableException> {
            runBlocking { JiraClient(jsonClient(engine), config).getStatusChangelog("MSG-1") }
        }
    }

    @Test
    fun `entries are sorted by id even if Jira returns them newest first`() {
        val changes = listOf(
            JiraChangelogEntryDto("20", items = listOf(JiraChangelogItemDto("status", "status", "B", "C"))),
            JiraChangelogEntryDto("10", items = listOf(JiraChangelogItemDto("status", "status", "A", "B"))),
        ).toStatusChanges()

        assertEquals(listOf(10L, 20L), changes.map { it.id })
    }

    @Test
    fun `browse url trims the trailing slash of the base url`() {
        val client = JiraClient(HttpClient(MockEngine { respond("") }), config.copy(baseUrl = "https://acme.atlassian.net/"))
        assertEquals("https://acme.atlassian.net/browse/MSG-1", client.browseUrl("MSG-1"))
    }

    private fun MockRequestHandleScope.ok(body: String) =
        respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))

    private fun jsonClient(engine: MockEngine) = HttpClient(engine) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
}
