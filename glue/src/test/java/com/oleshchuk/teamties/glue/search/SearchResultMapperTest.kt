package com.oleshchuk.teamties.glue.search

import com.oleshchuk.teamties.data.search.entities.DataSearchResult
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import com.oleshchuk.teamties.glue.search.mappers.toDomainOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchResultMapperTest {

    @Test
    fun `maps TASK to TaskResult`() {
        val data = DataSearchResult("TASK", "PROJ-1", "PROJ-1 — Fix", "To Do", "url", null, null)
        val result = data.toDomainOrNull()
        assertTrue(result is SearchResult.TaskResult)
        result as SearchResult.TaskResult
        assertEquals("PROJ-1", result.taskKey)
        assertEquals("url", result.url)
    }

    @Test
    fun `maps MESSAGE to MessageResult`() {
        val data = DataSearchResult("MESSAGE", "\$e", "@alice:localhost", "hi", null, "!room", "\$e")
        val result = data.toDomainOrNull()
        assertTrue(result is SearchResult.MessageResult)
        result as SearchResult.MessageResult
        assertEquals("!room", result.chatId.value)
        assertEquals("\$e", result.messageId.value)
        assertEquals("@alice:localhost", result.chatTitle)
    }

    @Test
    fun `MESSAGE takes chat title from the room titles`() {
        val data = DataSearchResult("MESSAGE", "\$e", "@alice:localhost", "hi", null, "!room", "\$e")
        val result = data.toDomainOrNull(mapOf("!room" to "bob")) as SearchResult.MessageResult
        assertEquals("@alice:localhost", result.title)
        assertEquals("bob", result.chatTitle)
    }

    @Test
    fun `unknown type maps to null`() {
        assertNull(DataSearchResult("OTHER", "1", "t", "s", null, null, null).toDomainOrNull())
    }
}
