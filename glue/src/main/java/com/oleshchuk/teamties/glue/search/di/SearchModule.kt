package com.oleshchuk.teamties.glue.search.di

import com.oleshchuk.teamties.feature.search.domain.repositories.SearchRepository
import com.oleshchuk.teamties.glue.search.SearchRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface SearchModule {

    @Binds
    fun bindSearchRepository(impl: SearchRepositoryImpl): SearchRepository

}
