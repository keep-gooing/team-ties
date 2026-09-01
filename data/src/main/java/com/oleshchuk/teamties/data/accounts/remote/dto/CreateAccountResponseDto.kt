package com.oleshchuk.teamties.data.accounts.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class CreateAccountResponseDto(
    val accessToken: String,
    val userId: String,
)
