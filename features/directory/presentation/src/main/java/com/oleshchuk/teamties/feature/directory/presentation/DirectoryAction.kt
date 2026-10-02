package com.oleshchuk.teamties.feature.directory.presentation

sealed class DirectoryAction {

    data class Search(val query: String) : DirectoryAction()

    data class OpenEmployee(val employeeId: String) : DirectoryAction()

}
