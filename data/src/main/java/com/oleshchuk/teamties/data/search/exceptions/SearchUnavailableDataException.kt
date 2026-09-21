package com.oleshchuk.teamties.data.search.exceptions

/** Thrown when the integration service cannot serve search results. */
class SearchUnavailableDataException(
    message: String = "Search failed",
    cause: Throwable? = null,
) : RuntimeException(message, cause)
