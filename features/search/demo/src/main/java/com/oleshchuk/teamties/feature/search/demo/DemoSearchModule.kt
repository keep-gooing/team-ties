package com.oleshchuk.teamties.feature.search.demo

import com.oleshchuk.teamties.feature.search.domain.repositories.SearchRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DemoSearchModule {

    @Binds
    fun bindSearchRepository(impl: DemoSearchRepository): SearchRepository

}
