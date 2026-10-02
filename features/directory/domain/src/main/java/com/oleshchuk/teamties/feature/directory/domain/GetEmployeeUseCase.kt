package com.oleshchuk.teamties.feature.directory.domain

import com.oleshchuk.teamties.feature.directory.domain.entities.Employee

interface GetEmployeeUseCase {

    suspend operator fun invoke(id: String): Employee

}
