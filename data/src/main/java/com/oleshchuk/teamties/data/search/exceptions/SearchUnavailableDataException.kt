package com.oleshchuk.teamties.data.search.exceptions

class SearchUnavailableDataException(
    message: String = "Search failed",
    cause: Throwable? = null,
) : RuntimeException(message, cause)
