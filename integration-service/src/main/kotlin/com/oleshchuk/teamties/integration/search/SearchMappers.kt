package com.oleshchuk.teamties.integration.search

import com.oleshchuk.teamties.integration.matrix.MatrixMessage
import com.oleshchuk.teamties.integration.model.Task

/** Maps a Jira [Task] into a unified [SearchResult]. */
fun Task.toSearchResult(): SearchResult = SearchResult(
    type = SearchResultType.TASK,
    id = key,
    title = "$key — $title",
    subtitle = status,
    url = url,
)

/** Maps a [MatrixMessage] into a unified [SearchResult]. */
fun MatrixMessage.toSearchResult(): SearchResult = SearchResult(
    type = SearchResultType.MESSAGE,
    id = eventId,
    title = sender,
    subtitle = body,
    roomId = roomId,
    eventId = eventId,
)

/**
 * Aggregates Jira tasks and Matrix messages into a single response, tasks first.
 * Pure function so the aggregation can be unit-tested.
 */
fun aggregateSearch(
    query: String,
    tasks: List<Task>,
    messages: List<MatrixMessage>,
): SearchResponse = SearchResponse(
    query = query,
    results = tasks.map { it.toSearchResult() } + messages.map { it.toSearchResult() },
)
