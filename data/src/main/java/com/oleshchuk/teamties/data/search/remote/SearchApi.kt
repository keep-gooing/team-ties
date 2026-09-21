package com.oleshchuk.teamties.data.search.remote

import com.oleshchuk.teamties.data.search.remote.dto.SearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

internal interface SearchApi {

    @GET("api/search")
    suspend fun search(@Query("q") query: String): SearchResponseDto

}
