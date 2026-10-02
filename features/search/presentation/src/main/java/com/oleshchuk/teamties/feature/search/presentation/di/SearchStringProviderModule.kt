package com.oleshchuk.teamties.feature.search.presentation.di

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.search.presentation.resources.SearchExceptionLocalizer
import com.oleshchuk.teamties.feature.search.presentation.resources.SearchStringProvider
import com.oleshchuk.teamties.feature.search.presentation.resources.SearchStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface SearchStringProviderModule {

    @Binds
    fun bindSearchStringProvider(
        impl: SearchStringProviderImpl
    ): SearchStringProvider

    @Binds
    @IntoSet
    fun bindSearchExceptionLocalizer(
        impl: SearchExceptionLocalizer
    ): ExceptionLocalizer

}
