package com.oleshchuk.teamties.data.tasks.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class CreateTaskRequestDto(
    val roomId: String,
    val summary: String,
    val description: String? = null,
    val priority: String? = null,
    val dueDate: String? = null,
    val status: String? = null,
    val assignToMe: Boolean = true,
)
