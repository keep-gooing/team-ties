package com.oleshchuk.teamties.data.search

import com.oleshchuk.teamties.data.SearchDataRepository
import com.oleshchuk.teamties.data.search.entities.DataSearchResult
import com.oleshchuk.teamties.data.search.exceptions.SearchUnavailableDataException
import com.oleshchuk.teamties.data.search.remote.SearchApi
import com.oleshchuk.teamties.data.search.remote.toDataSearchResult
import com.oleshchuk.teamties.core.essentials.coroutines.rethrowWrapped
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class SearchDataRepositoryImpl @Inject constructor(
    private val searchApi: SearchApi,
) : SearchDataRepository {

    override suspend fun search(query: String): List<DataSearchResult> {
        return rethrowWrapped({ SearchUnavailableDataException(cause = it) }) {
            searchApi.search(query).results.map { it.toDataSearchResult() }
        }
    }

}
