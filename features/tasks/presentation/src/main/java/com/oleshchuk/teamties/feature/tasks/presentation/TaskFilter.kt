package com.oleshchuk.teamties.feature.tasks.presentation

import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus.Category

enum class TaskFilter {
    ALL, TODO, IN_PROGRESS, DONE;

    fun matches(task: Task): Boolean = when (this) {
        ALL -> true
        TODO -> task.status.category == Category.TODO
        IN_PROGRESS -> task.status.category == Category.IN_PROGRESS
        DONE -> task.status.category == Category.DONE
    }
}
