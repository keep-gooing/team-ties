package com.oleshchuk.teamties.data.search.remote

import com.oleshchuk.teamties.data.search.entities.DataSearchResult
import com.oleshchuk.teamties.data.search.remote.dto.SearchResultDto

internal fun SearchResultDto.toDataSearchResult(): DataSearchResult = DataSearchResult(
    type = type,
    id = id,
    title = title,
    subtitle = subtitle,
    url = url,
    roomId = roomId,
    eventId = eventId,
)
