package com.oleshchuk.teamties.feature.directory.presentation

interface DirectoryRouter {

    fun navigateUp()

    fun openEmployee(employeeId: String)

    fun openChat(chatId: String, title: String)
}
