package com.oleshchuk.teamties.data.accounts.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class CreateAccountRequestDto(
    val username: String,
    val password: String,
    val auth: AuthRequestDto = AuthRequestDto(),
    val refreshToken: Boolean = false,
)

@Serializable
internal data class AuthRequestDto(
    val type: String = "m.login.dummy",
)
