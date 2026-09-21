package com.oleshchuk.teamties.data.search.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class SearchResponseDto(
    val query: String = "",
    val results: List<SearchResultDto> = emptyList(),
)

@Serializable
internal data class SearchResultDto(
    val type: String,
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String? = null,
    val roomId: String? = null,
    val eventId: String? = null,
)
