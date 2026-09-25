package com.oleshchuk.teamties.feature.tasks.presentation

import com.oleshchuk.teamties.core.essentials.entities.Id

interface TasksRouter {
    fun navigateUp()

    fun openTask(taskKey: String)

    fun launchCreateTask()

    fun showCreatedTask(taskKey: String)

    fun openChat(chatId: Id, title: String)
}
