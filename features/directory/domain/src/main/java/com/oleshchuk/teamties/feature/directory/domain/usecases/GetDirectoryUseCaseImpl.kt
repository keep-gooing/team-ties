package com.oleshchuk.teamties.feature.directory.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.directory.domain.GetDirectoryUseCase
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import javax.inject.Inject

internal class GetDirectoryUseCaseImpl @Inject constructor(
    private val repository: DirectoryRepository,
) : GetDirectoryUseCase {

    override fun invoke(): ListContainerFlow<Employee> {
        return repository.getEmployees()
    }

}
