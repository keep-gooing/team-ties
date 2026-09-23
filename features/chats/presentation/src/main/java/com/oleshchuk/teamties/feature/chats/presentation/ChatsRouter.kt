package com.oleshchuk.teamties.feature.chats.presentation

interface ChatsRouter {
    fun navigateUp()

    /**
     * Open the conversation [chatId], showing [title] in the toolbar.
     */
    fun openChat(chatId: String, title: String)

    /**
     * Navigate to the "My Tasks" screen (Jira tasks).
     */
    fun launchTasks()

    /**
     * Navigate to the employee directory.
     */
    fun launchDirectory()

    /**
     * Navigate to the calendar.
     */
    fun launchCalendar()

    /**
     * Navigate to cross-cutting search.
     */
    fun launchSearch()
}
