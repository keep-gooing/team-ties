package com.oleshchuk.teamties.data.directory

import com.oleshchuk.teamties.data.DirectoryDataRepository
import com.oleshchuk.teamties.data.directory.entities.DataEmployee
import com.oleshchuk.teamties.data.directory.exceptions.DirectoryUnavailableDataException
import com.oleshchuk.teamties.data.directory.remote.DirectoryApi
import com.oleshchuk.teamties.data.directory.remote.toDataEmployee
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DirectoryDataRepositoryImpl @Inject constructor(
    private val directoryApi: DirectoryApi,
) : DirectoryDataRepository {

    override suspend fun getEmployees(): List<DataEmployee> {
        return try {
            directoryApi.getEmployees().map { it.toDataEmployee() }
        } catch (e: Exception) {
            throw DirectoryUnavailableDataException(cause = e)
        }
    }

    override suspend fun getEmployee(id: String): DataEmployee {
        return try {
            directoryApi.getEmployee(id).toDataEmployee()
        } catch (e: Exception) {
            throw DirectoryUnavailableDataException("Failed to load employee $id", e)
        }
    }

}
