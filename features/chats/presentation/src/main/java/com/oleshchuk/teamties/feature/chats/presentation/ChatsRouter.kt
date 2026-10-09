package com.oleshchuk.teamties.feature.chats.presentation

interface ChatsRouter {
    fun navigateUp()

    fun openChat(chatId: String, title: String)

    fun launchTasks()

    fun openTask(taskKey: String)

    fun launchDirectory()

    fun launchCalendar()

    fun launchSearch()
}
