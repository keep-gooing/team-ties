package com.oleshchuk.teamties.glue.calendar.mappers

import com.oleshchuk.teamties.data.calendar.exceptions.CalendarUnavailableDataException
import com.oleshchuk.teamties.feature.calendar.domain.exceptions.CalendarUnavailableException
import com.oleshchuk.teamties.glue.rethrowMapped

internal inline fun <T> mapCalendarErrors(block: () -> T): T {
    return rethrowMapped<CalendarUnavailableDataException, T>({ CalendarUnavailableException(it) }, block)
}
