package com.oleshchuk.teamties.feature.tasks.presentation

sealed class TasksAction {

    data class ChangeStatus(val taskKey: String, val targetStatus: String) : TasksAction()

    data class LoadStatusOptions(val taskKey: String) : TasksAction()

    data class AdvanceStatus(val taskKey: String) : TasksAction()

    data class SelectFilter(val filter: TaskFilter) : TasksAction()

    data class OpenTask(val taskKey: String) : TasksAction()

    data object CreateTask : TasksAction()

}
