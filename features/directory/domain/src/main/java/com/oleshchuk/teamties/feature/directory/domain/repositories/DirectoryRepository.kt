package com.oleshchuk.teamties.feature.directory.domain.repositories

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee

interface DirectoryRepository {

    /**
     * Observe the list of all employees (reloadable).
     */
    fun getEmployees(): ListContainerFlow<Employee>

    /**
     * Load a single employee by id.
     */
    suspend fun getEmployee(id: String): Employee

}
