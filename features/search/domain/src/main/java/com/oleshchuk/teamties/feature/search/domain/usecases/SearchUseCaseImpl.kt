package com.oleshchuk.teamties.feature.search.domain.usecases

import com.oleshchuk.teamties.feature.search.domain.SearchUseCase
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import com.oleshchuk.teamties.feature.search.domain.repositories.SearchRepository
import javax.inject.Inject

internal class SearchUseCaseImpl @Inject constructor(
    private val repository: SearchRepository,
) : SearchUseCase {

    override suspend fun invoke(query: String): List<SearchResult> {
        if (query.isBlank()) return emptyList()
        return repository.search(query.trim())
    }

}
