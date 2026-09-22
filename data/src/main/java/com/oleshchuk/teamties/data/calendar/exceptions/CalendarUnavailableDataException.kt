package com.oleshchuk.teamties.data.calendar.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.feature.calendar.domain.resources.CalendarStringProvider

/** Thrown when the integration service cannot serve calendar data. */
class CalendarUnavailableDataException(
    message: String = "Failed to load the calendar",
    cause: Throwable? = null,
) : RuntimeException(message, cause), WithLocalizedMessage {

    override fun getLocalizedErrorMessage(stringProviderStore: StringProviderStore): String {
        return stringProviderStore<CalendarStringProvider>().calendarUnavailableErrorMessage
    }

}
