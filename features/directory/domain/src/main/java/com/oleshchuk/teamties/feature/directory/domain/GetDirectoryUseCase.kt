package com.oleshchuk.teamties.feature.directory.domain

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee

interface GetDirectoryUseCase {

    operator fun invoke(): ListContainerFlow<Employee>

}
