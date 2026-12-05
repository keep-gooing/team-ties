package com.oleshchuk.teamties.feature.calendar.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.calendar.domain.entities.Availability
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarEvent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class CalendarScreenTest : AbstractComposableTest() {

    private fun todayAt(hour: Int): String =
        LocalDate.now().atTime(LocalTime.of(hour, 0)).atZone(ZoneId.systemDefault()).toInstant().toString()

    @Test
    fun `busy banner and today's event with its location are shown`() = runTest {
        val event = CalendarEvent.Default(Id("1"), "Sprint planning", todayAt(10), todayAt(11), location = "Room 3")
        setContent { Content(TestState(Availability.BUSY, persistentListOf(event))) }

        onNodeWithText(context.getString(R.string.calendar_busy)).assertIsDisplayed()
        onNodeWithText("Sprint planning").assertIsDisplayed()
        onNodeWithText("Room 3").assertIsDisplayed()
    }

    @Test
    fun `event without location says so`() = runTest {
        val event = CalendarEvent.Default(Id("1"), "Focus time", todayAt(12), todayAt(13))
        setContent { Content(TestState(Availability.FREE, persistentListOf(event))) }

        onNodeWithText(context.getString(R.string.calendar_available)).assertIsDisplayed()
        onNodeWithText(context.getString(R.string.calendar_no_location)).assertIsDisplayed()
    }

    @Test
    fun `day without meetings shows the empty message`() = runTest {
        setContent { Content(TestState(Availability.UNKNOWN, persistentListOf())) }

        onNodeWithText(context.getString(R.string.calendar_availability_unknown)).assertIsDisplayed()
        onNodeWithText(context.getString(R.string.calendar_empty_day_message)).assertIsDisplayed()
    }

    @Test
    fun `tapping an event opens its details and close hides them`() = runTest {
        val event = CalendarEvent.Default(
            Id("1"), "Retro", todayAt(15), todayAt(16),
            location = "Online", meetingUrl = "https://meet.example/retro",
            organizer = "Olha", attendees = listOf("Bohdan", "Iryna"),
        )
        setContent { Content(TestState(Availability.BUSY, persistentListOf(event))) }

        onNodeWithText("Retro").performClick()

        onNodeWithText("Olha").assertIsDisplayed()
        onNodeWithText("Bohdan, Iryna").assertIsDisplayed()
        onNodeWithText("https://meet.example/retro").assertIsDisplayed()
        onNodeWithText(context.getString(R.string.calendar_detail_close)).performClick()
        onNodeWithText("Olha").assertDoesNotExist()
    }

    @Test
    fun `event without details says there is nothing to join`() = runTest {
        val event = CalendarEvent.Default(Id("1"), "Lunch", todayAt(13), todayAt(14), location = "Canteen")
        setContent { Content(TestState(Availability.BUSY, persistentListOf(event))) }

        onNodeWithText("Lunch").performClick()

        onNodeWithText(context.getString(R.string.calendar_detail_none)).assertIsDisplayed()
    }

    @androidx.compose.runtime.Composable
    private fun Content(state: CalendarViewModel.State) {
        Box(Modifier.fillMaxSize()) { CalendarContent(state) }
    }

    private data class TestState(
        override val availability: Availability,
        override val events: ImmutableList<CalendarEvent>,
    ) : CalendarViewModel.State
}
