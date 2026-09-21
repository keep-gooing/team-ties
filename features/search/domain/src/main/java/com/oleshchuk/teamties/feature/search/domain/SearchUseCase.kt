package com.oleshchuk.teamties.feature.search.domain

import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult

interface SearchUseCase {

    /**
     * Returns unified search results for [query] (blank query => empty list).
     */
    suspend operator fun invoke(query: String): List<SearchResult>

}
