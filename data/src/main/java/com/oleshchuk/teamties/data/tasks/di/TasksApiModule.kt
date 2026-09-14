package com.oleshchuk.teamties.data.tasks.di

import com.oleshchuk.teamties.core.data.network.NetworkConfig
import com.oleshchuk.teamties.data.tasks.remote.TasksApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object TasksApiModule {

    private val json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    @IntegrationRetrofit
    fun provideIntegrationRetrofit(
        networkConfig: NetworkConfig,
        client: OkHttpClient,
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(networkConfig.integrationBaseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideTasksApi(@IntegrationRetrofit retrofit: Retrofit): TasksApi {
        return retrofit.create()
    }

}
