package com.oleshchuk.teamties.feature.tasks.presentation

/**
 * Actions executed by [tasksScreen].
 */
sealed class TasksAction {

    /**
     * Change the status of task [taskKey] to [targetStatus].
     */
    data class ChangeStatus(val taskKey: String, val targetStatus: String) : TasksAction()

}
