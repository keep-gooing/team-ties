package com.oleshchuk.teamties.integration.jira

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JiraMappersTest {

    private val baseUrl = "https://acme.atlassian.net"

    @Test
    fun `maps a fully populated issue to Task`() {
        val dto = JiraIssueDto(
            id = "10001",
            key = "PROJ-1",
            fields = JiraFieldsDto(
                summary = "Fix login bug",
                status = JiraStatusDto(name = "In Progress"),
                assignee = JiraUserDto(displayName = "Olha O", emailAddress = "olha@acme.com"),
                updated = "2026-10-16T10:00:00.000+0000",
            ),
        )

        val task = dto.toTask(baseUrl)

        assertEquals("10001", task.id)
        assertEquals("PROJ-1", task.key)
        assertEquals("Fix login bug", task.title)
        assertEquals("In Progress", task.status)
        assertEquals("Olha O", task.assignee)
        assertEquals("https://acme.atlassian.net/browse/PROJ-1", task.url)
        assertEquals("2026-10-16T10:00:00.000+0000", task.updatedAt)
    }

    @Test
    fun `falls back to email when display name missing`() {
        val dto = JiraIssueDto(
            id = "2", key = "PROJ-2",
            fields = JiraFieldsDto(assignee = JiraUserDto(emailAddress = "bob@acme.com")),
        )

        assertEquals("bob@acme.com", dto.toTask(baseUrl).assignee)
    }

    @Test
    fun `handles missing optional fields with safe defaults`() {
        val dto = JiraIssueDto(id = "3", key = "PROJ-3", fields = JiraFieldsDto())

        val task = dto.toTask(baseUrl)

        assertEquals("(no summary)", task.title)
        assertEquals("Unknown", task.status)
        assertNull(task.assignee)
        assertEquals("", task.updatedAt)
    }

    @Test
    fun `trims trailing slash from base url when building browse link`() {
        val dto = JiraIssueDto(id = "4", key = "PROJ-4", fields = JiraFieldsDto())

        assertEquals(
            "https://acme.atlassian.net/browse/PROJ-4",
            dto.toTask("https://acme.atlassian.net/").url,
        )
    }

    @Test
    fun `maps the whole search response`() {
        val response = JiraSearchResponse(
            issues = listOf(
                JiraIssueDto("1", "PROJ-1", JiraFieldsDto(summary = "A")),
                JiraIssueDto("2", "PROJ-2", JiraFieldsDto(summary = "B")),
            )
        )

        val tasks = response.toTasks(baseUrl)

        assertEquals(2, tasks.size)
        assertEquals(listOf("PROJ-1", "PROJ-2"), tasks.map { it.key })
    }
}
