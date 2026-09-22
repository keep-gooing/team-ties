package com.oleshchuk.teamties.feature.tasks.domain.resources

import com.oleshchuk.teamties.core.essentials.resources.StringProvider

interface TasksStringProvider : StringProvider {
    val tasksUnavailableErrorMessage: String
}
