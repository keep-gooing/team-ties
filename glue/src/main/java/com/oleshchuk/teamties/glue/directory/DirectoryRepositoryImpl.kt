package com.oleshchuk.teamties.glue.directory

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.data.DirectoryDataRepository
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import com.oleshchuk.teamties.glue.directory.mappers.toDomainEmployee
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Binds the domain [DirectoryRepository] to the data layer: loads employees from
 * the integration service via [DirectoryDataRepository] and maps them to domain
 * entities. Backed by a [LazyFlowSubject] for reloadable list behaviour.
 */
@Singleton
internal class DirectoryRepositoryImpl @Inject constructor(
    private val dataRepository: DirectoryDataRepository,
) : DirectoryRepository {

    private val subject = ReloadableSource<List<Employee>> {
        emit(dataRepository.getEmployees().map { it.toDomainEmployee() })
    }

    override fun getEmployees(): ListContainerFlow<Employee> {
        return subject.listen()
    }

    override suspend fun getEmployee(id: String): Employee {
        return dataRepository.getEmployee(id).toDomainEmployee()
    }

}
