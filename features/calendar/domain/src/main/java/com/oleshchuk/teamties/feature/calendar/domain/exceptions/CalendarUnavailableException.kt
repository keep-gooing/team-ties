package com.oleshchuk.teamties.feature.calendar.domain.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

class CalendarUnavailableException(
    cause: Throwable? = null,
) : AbstractAppException("Calendar is unavailable", cause)
