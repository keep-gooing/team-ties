package com.oleshchuk.teamties.data.search.di

import com.oleshchuk.teamties.data.search.remote.SearchApi
import com.oleshchuk.teamties.data.tasks.di.IntegrationRetrofit
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object SearchApiModule {

    @Provides
    @Singleton
    fun provideSearchApi(@IntegrationRetrofit retrofit: Retrofit): SearchApi {
        return retrofit.create()
    }

}
