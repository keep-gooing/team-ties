package com.oleshchuk.teamties.core.data.network.clients

import com.oleshchuk.teamties.core.data.network.adapter.ContainerCallAdapterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Create a type-safe HTTP client - Retrofit. It is used for creating
 * API interfaces (e.g. AccountsApi) for sending HTTP-requests.
 */
internal fun createDefaultRetrofit(
    baseUrl: String,
    client: OkHttpClient,
    json: Json,
): Retrofit {
    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .addCallAdapterFactory(ContainerCallAdapterFactory(json))
        .build()
}
