package com.oleshchuk.teamties.feature.search.presentation

import com.oleshchuk.teamties.core.essentials.entities.Id

interface SearchRouter {

    fun navigateUp()

    fun openTask(taskKey: String)

    fun openMessage(chatId: Id, chatTitle: String)

    fun launchTasks()

    fun launchCreateTask()

    fun launchChats()

    fun launchDirectory()

    fun launchCalendar()
}
