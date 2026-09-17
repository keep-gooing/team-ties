package com.oleshchuk.teamties.feature.directory.presentation

/**
 * Actions executed by [directoryScreen].
 */
sealed class DirectoryAction {

    /** Filter the list by [query] (name or department). */
    data class Search(val query: String) : DirectoryAction()

    /** Open the card for the employee with [employeeId]. */
    data class OpenEmployee(val employeeId: String) : DirectoryAction()

}
