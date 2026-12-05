package com.oleshchuk.teamties.feature.search.presentation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.search.domain.SearchUseCase
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import com.oleshchuk.teamties.feature.search.domain.exceptions.SearchUnavailableException
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit

class SearchScreenTest : AbstractComposableTest() {

    private val task = SearchResult.TaskResult(Id("PROJ-1"), "PROJ-1 Fix login bug", "In Progress · High", "PROJ-1", "")
    private val message = SearchResult.MessageResult(
        Id("m1"), "Bob Brown", "login fails on staging", Id("@bob:localhost"), "Bob Brown", Id("m1"),
    )
    private val useCase = mockk<SearchUseCase>()
    private val router = mockk<SearchRouter>(relaxed = true)
    private val recent = RecentSearchesStore()

    private fun AbstractComposableTest.ComposeTestScope.showScreen() =
        setScreen(SearchViewModel(useCase, router, recent)) { searchScreen() }

    private fun AbstractComposableTest.ComposeTestScope.type(query: String) {
        onNode(hasSetTextAction()).performTextReplacement(query)
        ShadowLooper.idleMainLooper(400, TimeUnit.MILLISECONDS)
    }

    private fun AbstractComposableTest.ComposeTestScope.chip(label: String) =
        onNode(hasText(label, substring = true) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected))

    @Test
    fun `GIVEN empty query WHEN screen opened THEN start content with guides is shown`() = runTest {
        val screen = showScreen()

        assertEquals("Search", screen.title)
        onNodeWithText("What you can find").assertIsDisplayed()
        onNodeWithText("Popular guides").performScrollTo().assertIsDisplayed()
        onNodeWithText("How to create a task").performScrollTo().performClick()
        onNodeWithText("Create task").performScrollTo().performClick()

        verify { router.launchCreateTask() }
    }

    @Test
    fun `GIVEN query with matches WHEN results arrive THEN groups counts and help are shown`() = runTest {
        coEvery { useCase("login") } returns listOf(task, message)
        showScreen()

        type("login")

        chip("All · ").assertIsDisplayed()
        chip("Tasks · 1").performClick()
        chip("Messages · 1").performClick()
        onNodeWithText("Bob Brown").performClick()
        chip("Tasks · 1").performClick()
        onAllNodesWithText("PROJ-1", substring = true).onFirst().performClick()

        verify { router.openMessage(Id("@bob:localhost"), "Bob Brown") }
        verify { router.openTask("PROJ-1") }
        assertEquals(listOf("login"), recent.queries.value)
    }

    @Test
    fun `GIVEN query matching help only WHEN help scope chosen THEN articles are expanded`() = runTest {
        coEvery { useCase(any()) } returns emptyList()
        showScreen()

        type("task")
        chip("Help").performClick()

        onNodeWithText("How to create a task", substring = true).assertIsDisplayed()
        onAllNodesWithText("Create task").onFirst().performScrollTo().performClick()
        verify { router.launchCreateTask() }
    }

    @Test
    fun `GIVEN query without matches WHEN filtered THEN empty state offers show all and help`() = runTest {
        coEvery { useCase("staging") } returns listOf(message)
        coEvery { useCase("zzz") } returns emptyList()
        showScreen()

        type("staging")
        chip("Tasks").performClick()

        onNodeWithText("Nothing found for \"staging\"").assertIsDisplayed()
        onNodeWithText("Show results from all filters").performClick()
        onNodeWithText("Bob Brown").assertIsDisplayed()

        type("zzz")
        onNodeWithText("Browse help").performClick()
        onNodeWithText("Popular guides").assertIsDisplayed()
    }

    @Test
    fun `GIVEN failing search WHEN query typed THEN error container is shown and clear resets`() = runTest {
        coEvery { useCase(any()) } throws SearchUnavailableException()
        showScreen()

        type("login")
        onNodeWithContentDescription("Clear").performClick()

        onNodeWithText("What you can find").assertIsDisplayed()
    }

    @Test
    fun `GIVEN recent searches WHEN start content shown THEN recent items can be reused and cleared`() = runTest {
        coEvery { useCase(any()) } returns listOf(task)
        recent.add("release")
        showScreen()

        onNodeWithText("Recent searches").assertIsDisplayed()
        onAllNodesWithText("release").onFirst().performClick()
        onNode(hasSetTextAction()).performImeAction()
        onNodeWithContentDescription("Clear").performClick()
        onNodeWithText("Clear").performClick()

        assertEquals(emptyList<String>(), recent.queries.value)
    }

    @Test
    fun `GIVEN each scope WHEN query empty THEN scope specific hints and suggestions are shown`() = runTest {
        coEvery { useCase(any()) } returns listOf(task)
        showScreen()

        chip("Tasks").performClick()
        onNodeWithText("Find a Jira task", substring = true).assertIsDisplayed()
        chip("Messages").performClick()
        onNodeWithText("staging").performClick()
        onNodeWithContentDescription("Clear").performClick()
        chip("Help").performClick()
        onNodeWithText("Search tips").performScrollTo().performClick()
        chip("All").performClick()
        onNodeWithText("PROJ-1").performClick()

        assertEquals(listOf("PROJ-1", "staging"), recent.queries.value)
    }

}
