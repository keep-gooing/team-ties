package com.oleshchuk.teamties.data.accounts.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class SignInRequestDto(
    val user: String,
    val password: String,
    val type: String = "m.login.password",
)
