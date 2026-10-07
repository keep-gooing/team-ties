package com.oleshchuk.teamties.data.directory

import com.oleshchuk.teamties.data.DirectoryDataRepository
import com.oleshchuk.teamties.data.directory.entities.DataEmployee
import com.oleshchuk.teamties.data.directory.exceptions.DirectoryUnavailableDataException
import com.oleshchuk.teamties.data.directory.remote.DirectoryApi
import com.oleshchuk.teamties.data.directory.remote.toDataEmployee
import com.oleshchuk.teamties.core.essentials.coroutines.rethrowWrapped
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DirectoryDataRepositoryImpl @Inject constructor(
    private val directoryApi: DirectoryApi,
) : DirectoryDataRepository {

    override suspend fun getEmployees(): List<DataEmployee> {
        return rethrowWrapped({ DirectoryUnavailableDataException(cause = it) }) {
            directoryApi.getEmployees().map { it.toDataEmployee() }
        }
    }

    override suspend fun getEmployee(id: String): DataEmployee {
        return rethrowWrapped({ DirectoryUnavailableDataException("Failed to load employee $id", it) }) {
            directoryApi.getEmployee(id).toDataEmployee()
        }
    }

}
