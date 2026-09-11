package com.oleshchuk.teamties.integration.search

import kotlinx.serialization.Serializable

/** Source type of a unified search result. */
enum class SearchResultType { TASK, MESSAGE }

/**
 * Unified search result. Task-specific fields (`url`) and message-specific
 * fields (`roomId`, `eventId`) are nullable depending on [type], so the app can
 * navigate to the right destination.
 */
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
