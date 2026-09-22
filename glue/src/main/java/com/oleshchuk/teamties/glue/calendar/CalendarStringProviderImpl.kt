package com.oleshchuk.teamties.glue.calendar

import android.content.Context
import com.oleshchuk.teamties.feature.calendar.presentation.R as CalendarR
import com.oleshchuk.teamties.feature.calendar.domain.resources.CalendarStringProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class CalendarStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CalendarStringProvider {
    override val calendarUnavailableErrorMessage: String = context.getString(CalendarR.string.calendar_error_unavailable)
}
