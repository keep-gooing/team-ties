package com.oleshchuk.teamties.feature.init.presentation.di

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.init.presentation.resources.InitExceptionLocalizer
import com.oleshchuk.teamties.feature.init.presentation.resources.InitStringProvider
import com.oleshchuk.teamties.feature.init.presentation.resources.InitStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface InitStringProviderModule {

    @Binds
    fun bindInitStringProvider(
        impl: InitStringProviderImpl
    ): InitStringProvider

    @Binds
    @IntoSet
    fun bindInitExceptionLocalizer(
        impl: InitExceptionLocalizer
    ): ExceptionLocalizer

}
