package com.oleshchuk.teamties.feature.directory.presentation

interface DirectoryRouter {

    fun navigateUp()

    /**
     * Open the employee card for [employeeId].
     */
    fun openEmployee(employeeId: String)

    /**
     * Start (or open) a chat with the employee identified by [matrixUserId].
     */
    fun startChat(matrixUserId: String)
}
