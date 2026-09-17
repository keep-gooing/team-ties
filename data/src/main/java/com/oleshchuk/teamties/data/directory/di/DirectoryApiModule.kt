package com.oleshchuk.teamties.data.directory.di

import com.oleshchuk.teamties.data.directory.remote.DirectoryApi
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
internal object DirectoryApiModule {

    @Provides
    @Singleton
    fun provideDirectoryApi(@IntegrationRetrofit retrofit: Retrofit): DirectoryApi {
        return retrofit.create()
    }

}
