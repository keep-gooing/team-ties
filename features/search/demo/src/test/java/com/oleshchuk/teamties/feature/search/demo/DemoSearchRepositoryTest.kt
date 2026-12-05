@file:OptIn(ExperimentalCoroutinesApi::class)

package com.oleshchuk.teamties.feature.search.demo

import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoSearchRepositoryTest {

    private val dispatcher = StandardTestDispatcher()
    private val previousLocale = Locale.getDefault()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        Locale.setDefault(previousLocale)
    }

    private fun test(language: String, block: suspend TestScope.() -> Unit) {
        Locale.setDefault(Locale.forLanguageTag(language))
        runTest(dispatcher) { block() }
    }

    @Test
    fun `GIVEN english query WHEN searching THEN tasks and messages matching all words are returned`() = test("en") {
        val repository = DemoSearchRepository()

        val results = repository.search("  proj-1   ")

        assertTrue(results.any { it is SearchResult.TaskResult && it.taskKey == "PROJ-1" })
        assertTrue(results.any { it is SearchResult.MessageResult })
        assertTrue(repository.search("release notes").isNotEmpty())
        assertTrue(repository.search("nothing matches this").isEmpty())
        assertEquals(13, repository.search("").size)
    }

    @Test
    fun `GIVEN ukrainian query WHEN searching THEN ukrainian results are returned`() = test("uk") {
        val results = DemoSearchRepository().search("реліз")

        assertTrue(results.isNotEmpty())
        assertTrue(results.all { "${it.title} ${it.subtitle}".contains("реліз", ignoreCase = true) })
    }

}
