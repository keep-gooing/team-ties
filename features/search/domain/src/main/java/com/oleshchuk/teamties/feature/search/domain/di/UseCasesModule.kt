package com.oleshchuk.teamties.feature.search.domain.di

import com.oleshchuk.teamties.feature.search.domain.SearchUseCase
import com.oleshchuk.teamties.feature.search.domain.usecases.SearchUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface UseCasesModule {

    @Binds
    fun bindSearchUseCase(impl: SearchUseCaseImpl): SearchUseCase

}
