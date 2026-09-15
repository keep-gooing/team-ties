package com.oleshchuk.teamties.data.tasks.remote.dto

import kotlinx.serialization.Serializable

/** Request body for `POST /api/tasks/{key}/transition` on the integration service. */
@Serializable
internal data class TransitionRequestDto(
    val status: String,
)
