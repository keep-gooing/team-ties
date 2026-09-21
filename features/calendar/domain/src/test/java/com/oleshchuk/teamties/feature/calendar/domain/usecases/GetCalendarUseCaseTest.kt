package com.oleshchuk.teamties.feature.calendar.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.feature.calendar.domain.entities.CalendarOverview
import com.oleshchuk.teamties.feature.calendar.domain.repositories.CalendarRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import org.junit.Assert.assertSame
import org.junit.Test

class GetCalendarUseCaseTest {

    private val repository = mockk<CalendarRepository>()
    private val useCase = GetCalendarUseCaseImpl(repository)

    @Test
    fun `delegates flow from repository`() {
        val expected = mockk<Flow<Container<CalendarOverview>>>()
        every { repository.getCalendar() } returns expected

        assertSame(expected, useCase.invoke())
    }
}
