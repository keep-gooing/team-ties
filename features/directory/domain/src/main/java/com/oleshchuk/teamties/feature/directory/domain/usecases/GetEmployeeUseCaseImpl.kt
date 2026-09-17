package com.oleshchuk.teamties.feature.directory.domain.usecases

import com.oleshchuk.teamties.feature.directory.domain.GetEmployeeUseCase
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import javax.inject.Inject

internal class GetEmployeeUseCaseImpl @Inject constructor(
    private val repository: DirectoryRepository,
) : GetEmployeeUseCase {

    override suspend fun invoke(id: String): Employee {
        return repository.getEmployee(id)
    }

}
