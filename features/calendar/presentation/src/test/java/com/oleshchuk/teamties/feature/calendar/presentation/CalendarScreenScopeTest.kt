package com.oleshchuk.teamties.feature.calendar.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.calendar.domain.GetCalendarUseCase
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarEvent
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class CalendarScreenScopeTest : AbstractComposableTest() {

    @Test
    fun `GIVEN calendar WHEN screen shown THEN events are listed under its title`() = runTest {
        val start = Instant.now().plus(1, ChronoUnit.HOURS)
        val overview = CalendarOverview(
            availability = Availability.FREE,
            events = listOf(
                CalendarEvent.Default(
                    id = Id("1"),
                    title = "Sprint review",
                    start = start.toString(),
                    end = start.plus(1, ChronoUnit.HOURS).toString(),
                    location = "Room B",
                ),
            ),
        )
        val flow = MutableStateFlow<Container<CalendarOverview>>(successContainer(overview))
        val useCase = mockk<GetCalendarUseCase> { every { this@mockk.invoke() } returns flow }

        val screen = setScreen(CalendarViewModel(useCase)) { calendarScreen() }

        assertEquals("Calendar", screen.title)
        onNodeWithText("Sprint review").assertIsDisplayed()
    }

}
