package com.oleshchuk.teamties.data.search.di

import com.oleshchuk.teamties.data.SearchDataRepository
import com.oleshchuk.teamties.data.search.SearchDataRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface SearchModule {

    @Binds
    fun bindSearchDataRepository(impl: SearchDataRepositoryImpl): SearchDataRepository

}
