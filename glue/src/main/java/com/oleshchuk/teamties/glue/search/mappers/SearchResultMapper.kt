package com.oleshchuk.teamties.glue.search.mappers

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.search.entities.DataSearchResult
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult

fun DataSearchResult.toDomainOrNull(chatTitles: Map<String, String> = emptyMap()): SearchResult? = when (type.uppercase()) {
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
        chatId = Id(roomId.orEmpty()),
        chatTitle = chatTitles[roomId.orEmpty()] ?: title,
        messageId = Id(eventId.orEmpty()),
    )
    else -> null
}
