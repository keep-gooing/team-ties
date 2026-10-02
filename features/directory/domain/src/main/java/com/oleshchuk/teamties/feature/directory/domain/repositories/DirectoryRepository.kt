package com.oleshchuk.teamties.feature.directory.domain.repositories

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee

interface DirectoryRepository {

    fun getEmployees(): ListContainerFlow<Employee>

    suspend fun getEmployee(id: String): Employee

}
