package com.oleshchuk.teamties.integration.directory

import kotlinx.serialization.Serializable

@Serializable
data class Employee(
    val id: String,
    val name: String,
    val department: String,
    val role: String,
    val email: String? = null,
    val matrixUserId: String,
    val phone: String? = null,
    val office: String? = null,
    val timeZone: String? = null,
    val manager: String? = null,
    val status: String? = null,
    val startDate: String? = null,
    val skills: List<String> = emptyList(),
    val avatarUrl: String? = null,
)
