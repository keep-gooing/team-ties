package com.oleshchuk.teamties.feature.calendar.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.errorContainer
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.calendar.domain.GetCalendarUseCase
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarEvent
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import com.oleshchuk.teamties.feature.calendar.domain.exceptions.CalendarUnavailableException
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarViewModelTest : AbstractViewModelTest<CalendarViewModel>() {

    @MockK
    private lateinit var getCalendarUseCase: GetCalendarUseCase

    private val standup = CalendarEvent.Default(Id("1"), "Stand-up", "2026-12-05T09:00:00Z", "2026-12-05T09:15:00Z")
    private val review = CalendarEvent.Default(Id("2"), "Design review", "2026-12-05T14:00:00Z", "2026-12-05T15:00:00Z")

    private val calendarFlow = MutableStateFlow<Container<CalendarOverview>>(
        successContainer(CalendarOverview(Availability.BUSY, listOf(standup, review)))
    )

    override fun createViewModel(): CalendarViewModel {
        every { getCalendarUseCase.invoke() } returns calendarFlow
        return CalendarViewModel(getCalendarUseCase)
    }

    @Test
    fun `state exposes availability and events in the given order`() = runFlowTest {
        val state = viewModel.stateFlow.startCollecting().lastItem.unwrap()

        assertEquals(Availability.BUSY, state.availability)
        assertEquals(listOf("Stand-up", "Design review"), state.events.map { it.title })
    }

    @Test
    fun `new overview from the repository replaces the state`() = runFlowTest {
        val collector = viewModel.stateFlow.startCollecting()

        calendarFlow.value = successContainer(CalendarOverview(Availability.FREE, emptyList()))

        val state = collector.lastItem.unwrap()
        assertEquals(Availability.FREE, state.availability)
        assertTrue(state.events.isEmpty())
    }

    @Test
    fun `loading and error states are passed through`() = runFlowTest {
        val collector = viewModel.stateFlow.startCollecting()

        calendarFlow.value = pendingContainer()
        assertTrue(collector.lastItem is Container.Pending)

        val error = CalendarUnavailableException()
        calendarFlow.value = errorContainer(error)
        assertSame(error, (collector.lastItem as Container.Error).exception)
    }
}
