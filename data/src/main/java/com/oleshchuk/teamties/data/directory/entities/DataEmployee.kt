package com.oleshchuk.teamties.data.directory.entities

/** Data-layer representation of a directory employee. */
data class DataEmployee(
    val id: String,
    val name: String,
    val department: String,
    val role: String,
    val email: String?,
    val matrixUserId: String,
)
