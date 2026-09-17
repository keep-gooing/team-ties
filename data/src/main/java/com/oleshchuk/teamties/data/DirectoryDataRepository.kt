package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.directory.entities.DataEmployee

interface DirectoryDataRepository {

    suspend fun getEmployees(): List<DataEmployee>

    suspend fun getEmployee(id: String): DataEmployee

}
