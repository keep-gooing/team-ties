package com.oleshchuk.teamties.feature.calendar.domain.resources

import com.oleshchuk.teamties.core.essentials.resources.StringProvider

interface CalendarStringProvider : StringProvider {
    val calendarUnavailableErrorMessage: String
}
