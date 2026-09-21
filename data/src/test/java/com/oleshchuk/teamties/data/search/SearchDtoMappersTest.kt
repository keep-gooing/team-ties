package com.oleshchuk.teamties.data.search

import com.oleshchuk.teamties.data.search.remote.dto.SearchResultDto
import com.oleshchuk.teamties.data.search.remote.toDataSearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchDtoMappersTest {

    @Test
    fun `maps task result`() {
        val dto = SearchResultDto(
            type = "TASK", id = "PROJ-1", title = "PROJ-1 — Fix", subtitle = "To Do",
            url = "https://acme/browse/PROJ-1", roomId = null, eventId = null,
        )
        val data = dto.toDataSearchResult()
        assertEquals("TASK", data.type)
        assertEquals("https://acme/browse/PROJ-1", data.url)
        assertNull(data.roomId)
    }

    @Test
    fun `maps message result`() {
        val dto = SearchResultDto(
            type = "MESSAGE", id = "\$e", title = "@alice:localhost", subtitle = "hi",
            url = null, roomId = "!room", eventId = "\$e",
        )
        val data = dto.toDataSearchResult()
        assertEquals("MESSAGE", data.type)
        assertEquals("!room", data.roomId)
        assertEquals("\$e", data.eventId)
        assertNull(data.url)
    }
}
