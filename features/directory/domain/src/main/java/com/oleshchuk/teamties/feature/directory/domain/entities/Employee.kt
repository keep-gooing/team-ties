package com.oleshchuk.teamties.feature.directory.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

interface Employee {

    val id: Id

    val name: String

    val department: String

    val role: String

    val email: String?

    val messengerUserId: Id

    val phone: String?

    val office: String?

    val timeZone: String?

    val manager: String?

    val status: String?

    val startDate: String?

    val skills: List<String>

    val avatarUrl: String?

    data class Default(
        override val id: Id,
        override val name: String,
        override val department: String,
        override val role: String,
        override val email: String? = null,
        override val messengerUserId: Id,
        override val phone: String? = null,
        override val office: String? = null,
        override val timeZone: String? = null,
        override val manager: String? = null,
        override val status: String? = null,
        override val startDate: String? = null,
        override val skills: List<String> = emptyList(),
        override val avatarUrl: String? = null,
    ) : Employee
}
