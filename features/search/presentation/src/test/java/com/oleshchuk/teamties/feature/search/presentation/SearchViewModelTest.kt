package com.oleshchuk.teamties.feature.search.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.search.domain.SearchUseCase
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import com.oleshchuk.teamties.feature.search.domain.exceptions.SearchUnavailableException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest : AbstractViewModelTest<SearchViewModel>() {

    @MockK
    private lateinit var searchUseCase: SearchUseCase

    @RelaxedMockK
    private lateinit var router: SearchRouter

    private val recentSearches = RecentSearchesStore()

    private val task = SearchResult.TaskResult(Id("PROJ-1"), "PROJ-1 — Fix login", "In Progress", "PROJ-1", "https://acme/browse/PROJ-1")
    private val message = SearchResult.MessageResult(
        Id("\$evt"), "@bob:localhost", "login is broken", Id("!room:localhost"), "Team", Id("\$evt"),
    )

    override fun createViewModel() = SearchViewModel(searchUseCase, router, recentSearches)

    @Test
    fun `query is searched only after the user stops typing`() = runTest {
        coEvery { searchUseCase(any()) } returns listOf(task)

        viewModel.onQueryChange("log")
        advanceTimeBy(100)
        viewModel.onQueryChange("login")
        advanceUntilIdle()

        coVerify(exactly = 0) { searchUseCase("log") }
        coVerify(exactly = 1) { searchUseCase("login") }
        assertEquals("login", viewModel.query.value)
        assertEquals(listOf(task), (viewModel.results.value as Container.Success).value)
    }

    @Test
    fun `results are pending while the request is in flight`() = runTest {
        val gate = CompletableDeferred<List<SearchResult>>()
        coEvery { searchUseCase("login") } coAnswers { gate.await() }

        viewModel.onQueryChange("login")
        advanceTimeBy(301)

        assertTrue(viewModel.results.value is Container.Pending)
        gate.complete(emptyList())
        advanceUntilIdle()
        assertEquals(emptyList<SearchResult>(), (viewModel.results.value as Container.Success).value)
    }

    @Test
    fun `failed search becomes an error state`() = runTest {
        val error = SearchUnavailableException()
        coEvery { searchUseCase(any()) } throws error

        viewModel.onQueryChange("login")
        advanceUntilIdle()

        assertSame(error, (viewModel.results.value as Container.Error).exception)
    }

    @Test
    fun `clearing the query drops results without calling the backend`() = runTest {
        coEvery { searchUseCase(any()) } returns listOf(task)
        viewModel.onQueryChange("login")
        advanceUntilIdle()

        viewModel.onQueryChange("   ")
        advanceUntilIdle()

        assertEquals(emptyList<SearchResult>(), (viewModel.results.value as Container.Success).value)
        coVerify(exactly = 1) { searchUseCase(any()) }
    }

    @Test
    fun `task result opens the task and remembers the query`() = runTest {
        coEvery { searchUseCase(any()) } returns listOf(task)
        viewModel.onQueryChange("PROJ-1")

        viewModel.openResult(task)

        verify(exactly = 1) { router.openTask("PROJ-1") }
        assertEquals(listOf("PROJ-1"), viewModel.recentQueries.value)
    }

    @Test
    fun `message result opens its chat by title`() = runTest {
        viewModel.openResult(message)

        verify(exactly = 1) { router.openMessage(Id("!room:localhost"), "Team") }
    }

    @Test
    fun `suggestion runs the search and is stored as recent`() = runTest {
        coEvery { searchUseCase("release") } returns emptyList()

        viewModel.onSuggestionClick("release")
        advanceUntilIdle()

        coVerify(exactly = 1) { searchUseCase("release") }
        assertEquals(listOf("release"), viewModel.recentQueries.value)
    }

    @Test
    fun `submit stores the query and clear forgets recent searches`() = runTest {
        coEvery { searchUseCase(any()) } returns emptyList()
        viewModel.onQueryChange("staging")
        viewModel.onSubmit()
        assertEquals(listOf("staging"), viewModel.recentQueries.value)

        viewModel.clearRecent()

        assertTrue(viewModel.recentQueries.value.isEmpty())
    }

    @Test
    fun `scope change is exposed to the screen`() = runTest {
        viewModel.onScopeChange(SearchScope.MESSAGES)

        assertEquals(SearchScope.MESSAGES, viewModel.scope.value)
    }

    @Test
    fun `every help action is routed to its screen`() = runTest {
        HelpAction.entries.forEach(viewModel::runHelpAction)

        verify(exactly = 1) { router.launchTasks() }
        verify(exactly = 1) { router.launchCreateTask() }
        verify(exactly = 1) { router.launchChats() }
        verify(exactly = 1) { router.launchDirectory() }
        verify(exactly = 1) { router.launchCalendar() }
    }
}
