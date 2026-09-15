package com.oleshchuk.teamties.data.tasks.remote.dto

import kotlinx.serialization.Serializable

/** Request body for `POST /api/tasks` on the integration service. */
@Serializable
internal data class CreateTaskRequestDto(
    val roomId: String,
    val summary: String,
    val description: String? = null,
)
