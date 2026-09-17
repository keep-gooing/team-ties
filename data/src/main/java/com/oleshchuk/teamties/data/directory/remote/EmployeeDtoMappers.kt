package com.oleshchuk.teamties.data.directory.remote

import com.oleshchuk.teamties.data.directory.entities.DataEmployee
import com.oleshchuk.teamties.data.directory.remote.dto.EmployeeDto

internal fun EmployeeDto.toDataEmployee(): DataEmployee = DataEmployee(
    id = id,
    name = name,
    department = department,
    role = role,
    email = email,
    matrixUserId = matrixUserId,
)
