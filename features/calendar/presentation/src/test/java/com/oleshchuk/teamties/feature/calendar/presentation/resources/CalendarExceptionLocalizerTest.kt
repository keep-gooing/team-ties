package com.oleshchuk.teamties.feature.calendar.presentation.resources

import com.oleshchuk.teamties.feature.calendar.domain.exceptions.CalendarUnavailableException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalendarExceptionLocalizerTest {

    private val localizer = CalendarExceptionLocalizer(
        object : CalendarStringProvider {
            override val calendarUnavailableErrorMessage = "Calendar is unavailable"
        }
    )

    @Test
    fun `calendar outage gets its own message`() {
        assertEquals("Calendar is unavailable", localizer.localize(CalendarUnavailableException()))
    }

    @Test
    fun `other exceptions are left to the next localizer`() {
        assertNull(localizer.localize(IllegalArgumentException()))
    }
}
