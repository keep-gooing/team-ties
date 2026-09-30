package com.oleshchuk.teamties.glue.directory.mappers

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.directory.entities.DataEmployee
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee

fun DataEmployee.toDomainEmployee(): Employee = Employee.Default(
    id = Id(id),
    name = name,
    department = department,
    role = role,
    email = email,
    messengerUserId = Id(matrixUserId),
    phone = phone,
    office = office,
    timeZone = timeZone,
    manager = manager,
    status = status,
    startDate = startDate,
    skills = skills,
    avatarUrl = avatarUrl,
)
