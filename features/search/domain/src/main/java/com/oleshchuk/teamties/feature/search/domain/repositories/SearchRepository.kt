package com.oleshchuk.teamties.feature.search.domain.repositories

import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult

interface SearchRepository {

    /**
     * Run a cross-cutting search (tasks + messages) for [query].
     */
    suspend fun search(query: String): List<SearchResult>

}
