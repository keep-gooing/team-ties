package com.oleshchuk.teamties.integration.directory

import kotlinx.serialization.Serializable

/**
 * Employee directory entry. The [matrixUserId] (e.g. `@alice:localhost`) lets
 * the app start a chat with this person.
 */
@Serializable
data class Employee(
    val id: String,
    val name: String,
    val department: String,
    val role: String,
    val email: String? = null,
    val matrixUserId: String,
)
