package com.oleshchuk.teamties.glue.search

import com.oleshchuk.teamties.data.SearchDataRepository
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import com.oleshchuk.teamties.feature.search.domain.repositories.SearchRepository
import com.oleshchuk.teamties.glue.search.mappers.toDomainOrNull
import javax.inject.Inject
import javax.inject.Singleton
import com.oleshchuk.teamties.glue.search.mappers.mapSearchErrors

@Singleton
internal class SearchRepositoryImpl @Inject constructor(
    private val dataRepository: SearchDataRepository,
) : SearchRepository {

    override suspend fun search(query: String): List<SearchResult> {
        return mapSearchErrors { dataRepository.search(query) }.mapNotNull { it.toDomainOrNull() }
    }

}
