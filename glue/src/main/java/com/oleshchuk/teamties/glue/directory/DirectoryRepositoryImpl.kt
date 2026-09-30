package com.oleshchuk.teamties.glue.directory

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.data.DirectoryDataRepository
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import com.oleshchuk.teamties.glue.directory.mappers.toDomainEmployee
import javax.inject.Inject
import javax.inject.Singleton
import com.oleshchuk.teamties.glue.directory.mappers.mapDirectoryErrors

@Singleton
internal class DirectoryRepositoryImpl @Inject constructor(
    private val dataRepository: DirectoryDataRepository,
) : DirectoryRepository {

    private val subject = ReloadableSource<List<Employee>> {
        emit(mapDirectoryErrors { dataRepository.getEmployees() }.map { it.toDomainEmployee() })
    }

    override fun getEmployees(): ListContainerFlow<Employee> {
        return subject.listen()
    }

    override suspend fun getEmployee(id: String): Employee {
        return mapDirectoryErrors { dataRepository.getEmployee(id) }.toDomainEmployee()
    }

}
