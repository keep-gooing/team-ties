package com.oleshchuk.teamties.data.accounts.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class SetDisplayNameRequestDto(
    val displayname: String,
)
