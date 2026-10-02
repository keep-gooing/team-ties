package com.oleshchuk.teamties.feature.search.domain.repositories

import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult

interface SearchRepository {

    suspend fun search(query: String): List<SearchResult>

}
