package com.oleshchuk.teamties.feature.calendar.presentation.resources

import android.content.Context
import com.oleshchuk.teamties.feature.calendar.presentation.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class CalendarStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CalendarStringProvider {

    override val calendarUnavailableErrorMessage: String
        get() = context.getString(R.string.calendar_error_unavailable)

}
