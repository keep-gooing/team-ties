package com.oleshchuk.teamties.feature.directory.presentation

interface DirectoryRouter {

    fun navigateUp()

    /**
     * Open the employee card for [employeeId].
     */
    fun openEmployee(employeeId: String)

    /**
     * Open the conversation [chatId], showing [title] in the toolbar.
     */
    fun openChat(chatId: String, title: String)
}
