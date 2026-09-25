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
    phone = phone,
    office = office,
    timeZone = timeZone,
    manager = manager,
    status = status,
    startDate = startDate,
    skills = skills,
    avatarUrl = avatarUrl,
)
