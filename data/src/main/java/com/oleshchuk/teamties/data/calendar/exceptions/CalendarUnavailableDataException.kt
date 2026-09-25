package com.oleshchuk.teamties.data.calendar.exceptions

class CalendarUnavailableDataException(
    message: String = "Failed to load the calendar",
    cause: Throwable? = null,
) : RuntimeException(message, cause)
