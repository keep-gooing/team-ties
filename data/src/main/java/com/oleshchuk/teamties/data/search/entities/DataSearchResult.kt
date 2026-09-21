package com.oleshchuk.teamties.data.search.entities

/** Data-layer search result; [type] is "TASK" or "MESSAGE". */
data class DataSearchResult(
    val type: String,
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String?,
    val roomId: String?,
    val eventId: String?,
)
