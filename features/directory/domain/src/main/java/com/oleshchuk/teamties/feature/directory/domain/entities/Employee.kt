package com.oleshchuk.teamties.feature.directory.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

/**
 * An employee in the corporate directory.
 */
interface Employee {

    val id: Id

    val name: String

    val department: String

    val role: String

    val email: String?

    /**
     * Matrix user id (e.g. `@alice:localhost`) used to start a chat.
     */
    val matrixUserId: String

    data class Default(
        override val id: Id,
        override val name: String,
        override val department: String,
        override val role: String,
        override val email: String? = null,
        override val matrixUserId: String,
    ) : Employee
}
