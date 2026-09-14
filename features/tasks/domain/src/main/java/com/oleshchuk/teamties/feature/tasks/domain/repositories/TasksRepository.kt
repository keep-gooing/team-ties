package com.oleshchuk.teamties.feature.tasks.domain.repositories

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task

interface TasksRepository {

    /**
     * Observe the list of tasks assigned to the current user. The returned flow
     * is reloadable (supports pull-to-refresh).
     */
    fun getMyTasks(): ListContainerFlow<Task>

}
