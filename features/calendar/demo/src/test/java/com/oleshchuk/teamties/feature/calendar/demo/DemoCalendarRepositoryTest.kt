@file:OptIn(ExperimentalCoroutinesApi::class)

package com.oleshchuk.teamties.feature.calendar.demo

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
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
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class DemoCalendarRepositoryTest {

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
    fun `GIVEN english locale WHEN calendar loaded THEN events are consistent`() = test("en") {
        val overview = load()

        assertEquals(Availability.FREE, overview.availability)
        assertEquals(11, overview.events.size)
        assertEquals("Daily standup", overview.events.first().title)
        overview.events.forEach { event ->
            assertTrue(Instant.parse(event.end).isAfter(Instant.parse(event.start)))
        }
        assertEquals(overview.events.size, overview.events.map { it.id }.toSet().size)
    }

    @Test
    fun `GIVEN ukrainian locale WHEN calendar loaded THEN ukrainian events are returned`() = test("uk") {
        val overview = load()

        assertEquals(11, overview.events.size)
        assertEquals("Щоденний стендап", overview.events.first().title)
        assertNotEquals("Daily standup", overview.events.last().title)
    }

    private suspend fun load(): CalendarOverview =
        DemoCalendarRepository().getCalendar()
            .filterIsInstance<Container.Success<CalendarOverview>>()
            .first()
            .value

}
