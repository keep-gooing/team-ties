package com.oleshchuk.teamties.feature.tasks.presentation.resources

import android.content.Context
import com.oleshchuk.teamties.feature.tasks.presentation.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class TasksStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : TasksStringProvider {

    override val tasksUnavailableErrorMessage: String
        get() = context.getString(R.string.tasks_error_unavailable)

}
