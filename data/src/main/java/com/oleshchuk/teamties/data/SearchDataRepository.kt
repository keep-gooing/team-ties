package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.search.entities.DataSearchResult

interface SearchDataRepository {

    suspend fun search(query: String): List<DataSearchResult>

}
