package com.oleshchuk.teamties.core.data.network.dto

import kotlinx.serialization.Serializable

/**
 * DTO of all (probably) error responses from the server.
 */
@Serializable
@PublishedApi
internal data class ErrorDto(
    val errcode: String?,
    val error: String?,
)
