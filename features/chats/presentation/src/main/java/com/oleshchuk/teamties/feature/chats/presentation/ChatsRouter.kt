package com.oleshchuk.teamties.feature.chats.presentation

interface ChatsRouter {
    fun navigateUp()

    /**
     * Navigate to the "My Tasks" screen (Jira tasks).
     */
    fun launchTasks()
}
