package com.oleshchuk.teamties.glue.search.mappers

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.search.entities.DataSearchResult
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult

/** Maps a data-layer search result into the domain sealed type (null if unknown). */
fun DataSearchResult.toDomainOrNull(): SearchResult? = when (type.uppercase()) {
    "TASK" -> SearchResult.TaskResult(
        id = Id(id),
        title = title,
        subtitle = subtitle,
        taskKey = id,
        url = url.orEmpty(),
    )
    "MESSAGE" -> SearchResult.MessageResult(
        id = Id(id),
        title = title,
        subtitle = subtitle,
        roomId = roomId.orEmpty(),
        eventId = eventId.orEmpty(),
    )
    else -> null
}
