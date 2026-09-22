package com.oleshchuk.teamties.glue.search.di

import com.oleshchuk.teamties.feature.search.domain.repositories.SearchRepository
import com.oleshchuk.teamties.feature.search.domain.resources.SearchStringProvider
import com.oleshchuk.teamties.glue.search.SearchRepositoryImpl
import com.oleshchuk.teamties.glue.search.SearchStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap
import dagger.multibindings.ClassKey
import com.oleshchuk.teamties.core.essentials.resources.StringProvider

@Module
@InstallIn(SingletonComponent::class)
internal interface SearchModule {

    @Binds
    fun bindSearchRepository(impl: SearchRepositoryImpl): SearchRepository

    @Binds
    @IntoMap
    @ClassKey(SearchStringProvider::class)
    fun bindSearchStringProvider(impl: SearchStringProviderImpl): StringProvider

}
