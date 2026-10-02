package com.oleshchuk.teamties.feature.search.domain

import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult

interface SearchUseCase {

    suspend operator fun invoke(query: String): List<SearchResult>

}
