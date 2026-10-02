package com.oleshchuk.teamties.feature.directory.presentation.di

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.directory.presentation.resources.DirectoryExceptionLocalizer
import com.oleshchuk.teamties.feature.directory.presentation.resources.DirectoryStringProvider
import com.oleshchuk.teamties.feature.directory.presentation.resources.DirectoryStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface DirectoryStringProviderModule {

    @Binds
    fun bindDirectoryStringProvider(
        impl: DirectoryStringProviderImpl
    ): DirectoryStringProvider

    @Binds
    @IntoSet
    fun bindDirectoryExceptionLocalizer(
        impl: DirectoryExceptionLocalizer
    ): ExceptionLocalizer

}
