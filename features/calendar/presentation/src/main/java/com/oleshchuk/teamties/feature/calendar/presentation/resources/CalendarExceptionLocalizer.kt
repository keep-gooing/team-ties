package com.oleshchuk.teamties.feature.calendar.presentation.resources

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.calendar.domain.exceptions.CalendarUnavailableException
import javax.inject.Inject

internal class CalendarExceptionLocalizer @Inject constructor(
    private val stringProvider: CalendarStringProvider,
) : ExceptionLocalizer {

    override fun localize(exception: Exception): String? = when (exception) {
        is CalendarUnavailableException -> stringProvider.calendarUnavailableErrorMessage
        else -> null
    }

}
