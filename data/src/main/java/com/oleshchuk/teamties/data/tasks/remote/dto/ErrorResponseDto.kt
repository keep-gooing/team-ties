package com.oleshchuk.teamties.data.tasks.remote.dto

import kotlinx.serialization.Serializable

@Serializable
class ErrorResponseDto(
    val error: String? = null
)
