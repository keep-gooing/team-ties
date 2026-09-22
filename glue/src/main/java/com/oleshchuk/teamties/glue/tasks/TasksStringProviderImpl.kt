package com.oleshchuk.teamties.glue.tasks

import android.content.Context
import com.oleshchuk.teamties.feature.tasks.presentation.R as TasksR
import com.oleshchuk.teamties.feature.tasks.domain.resources.TasksStringProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class TasksStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : TasksStringProvider {
    override val tasksUnavailableErrorMessage: String = context.getString(TasksR.string.tasks_error_unavailable)
}
