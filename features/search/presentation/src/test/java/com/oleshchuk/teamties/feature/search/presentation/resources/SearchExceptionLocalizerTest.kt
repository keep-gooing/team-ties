package com.oleshchuk.teamties.feature.search.presentation.resources

import com.oleshchuk.teamties.feature.search.domain.exceptions.SearchUnavailableException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchExceptionLocalizerTest {

    private val localizer = SearchExceptionLocalizer(
        object : SearchStringProvider {
            override val searchUnavailableErrorMessage = "Search is unavailable"
        }
    )

    @Test
    fun `search outage gets its own message`() {
        assertEquals("Search is unavailable", localizer.localize(SearchUnavailableException()))
    }

    @Test
    fun `other exceptions are left to the next localizer`() {
        assertNull(localizer.localize(RuntimeException()))
    }
}
