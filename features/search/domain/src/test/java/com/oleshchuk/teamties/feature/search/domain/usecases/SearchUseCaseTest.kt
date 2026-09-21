package com.oleshchuk.teamties.feature.search.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import com.oleshchuk.teamties.feature.search.domain.repositories.SearchRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchUseCaseTest {

    private val repository = mockk<SearchRepository>()
    private val useCase = SearchUseCaseImpl(repository)

    @Test
    fun `returns empty list for blank query without hitting repository`() = runTest {
        assertEquals(emptyList<SearchResult>(), useCase.invoke("   "))
        coVerify(exactly = 0) { repository.search(any()) }
    }

    @Test
    fun `delegates trimmed query to repository`() = runTest {
        val expected = listOf<SearchResult>(
            SearchResult.TaskResult(Id("PROJ-1"), "PROJ-1 — Fix", "To Do", "PROJ-1", "url"),
        )
        coEvery { repository.search("login") } returns expected

        val result = useCase.invoke("  login  ")

        assertEquals(expected, result)
        coVerify(exactly = 1) { repository.search("login") }
    }
}
