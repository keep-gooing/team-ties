package com.oleshchuk.teamties.data.directory.remote.dto

import kotlinx.serialization.Serializable

/** Wire DTO for the integration service `/api/directory` endpoints. */
@Serializable
internal data class EmployeeDto(
    val id: String,
    val name: String,
    val department: String,
    val role: String,
    val email: String? = null,
    val matrixUserId: String,
)
