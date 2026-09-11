package com.oleshchuk.teamties.integration.search

import com.oleshchuk.teamties.integration.matrix.MatrixMessage
import com.oleshchuk.teamties.integration.model.Task
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchMappersTest {

    private fun task(key: String) = Task(
        id = "1", key = key, title = "Fix login", status = "To Do",
        assignee = null, url = "https://acme.atlassian.net/browse/$key", updatedAt = "",
    )

    @Test
    fun `maps task to search result`() {
        val r = task("PROJ-1").toSearchResult()
        assertEquals(SearchResultType.TASK, r.type)
        assertEquals("PROJ-1", r.id)
        assertEquals("PROJ-1 — Fix login", r.title)
        assertEquals("To Do", r.subtitle)
        assertEquals("https://acme.atlassian.net/browse/PROJ-1", r.url)
    }

    @Test
    fun `maps message to search result`() {
        val r = MatrixMessage("!room:localhost", "\$evt", "@alice:localhost", "hello world").toSearchResult()
        assertEquals(SearchResultType.MESSAGE, r.type)
        assertEquals("\$evt", r.id)
        assertEquals("@alice:localhost", r.title)
        assertEquals("hello world", r.subtitle)
        assertEquals("!room:localhost", r.roomId)
        assertEquals("\$evt", r.eventId)
    }

    @Test
    fun `aggregates tasks first then messages`() {
        val response = aggregateSearch(
            query = "login",
            tasks = listOf(task("PROJ-1"), task("PROJ-2")),
            messages = listOf(MatrixMessage("!r", "\$e", "@bob:localhost", "login broke")),
        )

        assertEquals("login", response.query)
        assertEquals(3, response.results.size)
        assertEquals(
            listOf(SearchResultType.TASK, SearchResultType.TASK, SearchResultType.MESSAGE),
            response.results.map { it.type },
        )
    }

    @Test
    fun `empty sources produce empty results`() {
        val response = aggregateSearch("x", emptyList(), emptyList())
        assertEquals(0, response.results.size)
    }
}
