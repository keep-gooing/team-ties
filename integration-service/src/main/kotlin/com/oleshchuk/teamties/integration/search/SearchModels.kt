package com.oleshchuk.teamties.integration.search

import kotlinx.serialization.Serializable

enum class SearchResultType { TASK, MESSAGE }

@Serializable
data class SearchResult(
    val type: SearchResultType,
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String? = null,
    val roomId: String? = null,
    val eventId: String? = null,
)

@Serializable
data class SearchResponse(
    val query: String,
    val results: List<SearchResult>,
)
