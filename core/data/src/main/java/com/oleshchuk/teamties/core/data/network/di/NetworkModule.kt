package com.oleshchuk.teamties.core.data.network.di

import com.oleshchuk.teamties.core.data.network.NetworkConfig
import com.oleshchuk.teamties.core.data.network.clients.createDefaultOkHttpClient
import com.oleshchuk.teamties.core.data.network.clients.createDefaultRetrofit
import com.oleshchuk.teamties.core.data.network.converters.createDefaultJson
import com.oleshchuk.teamties.core.data.network.interceptors.AuthInterceptor
import com.oleshchuk.teamties.core.data.network.interceptors.createHttpLoggingInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideDefaultJson(networkConfig: NetworkConfig): Json {
        return createDefaultJson(isDebug = networkConfig.isDebug)
    }

    @Provides
    @Singleton
    fun provideOkHttp(
        networkConfig: NetworkConfig,
        authInterceptor: AuthInterceptor,
    ): OkHttpClient {
        return createDefaultOkHttpClient(
            timeout = networkConfig.timeout,
            interceptors = listOf(
                createHttpLoggingInterceptor(isDebug = networkConfig.isDebug),
                authInterceptor,
            )
        )
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        networkConfig: NetworkConfig,
        client: OkHttpClient,
        json: Json,
    ): Retrofit {
        return createDefaultRetrofit(
            baseUrl = networkConfig.baseUrl,
            client = client,
            json = json,
        )
    }

}
