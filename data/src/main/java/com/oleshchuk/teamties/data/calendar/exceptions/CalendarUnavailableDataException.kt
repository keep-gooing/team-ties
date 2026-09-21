package com.oleshchuk.teamties.data.calendar.exceptions

/** Thrown when the integration service cannot serve calendar data. */
class CalendarUnavailableDataException(
    message: String = "Failed to load the calendar",
    cause: Throwable? = null,
) : RuntimeException(message, cause)
