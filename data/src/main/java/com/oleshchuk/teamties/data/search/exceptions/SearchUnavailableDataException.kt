package com.oleshchuk.teamties.data.search.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.feature.search.domain.resources.SearchStringProvider

/** Thrown when the integration service cannot serve search results. */
class SearchUnavailableDataException(
    message: String = "Search failed",
    cause: Throwable? = null,
) : RuntimeException(message, cause), WithLocalizedMessage {

    override fun getLocalizedErrorMessage(stringProviderStore: StringProviderStore): String {
        return stringProviderStore<SearchStringProvider>().searchUnavailableErrorMessage
    }

}
