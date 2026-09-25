package com.oleshchuk.teamties.data.tasks.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class TransitionRequestDto(
    val status: String,
)
