package com.oleshchuk.teamties.glue.directory.di

import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import com.oleshchuk.teamties.feature.directory.domain.resources.DirectoryStringProvider
import com.oleshchuk.teamties.glue.directory.DirectoryRepositoryImpl
import com.oleshchuk.teamties.glue.directory.DirectoryStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap
import dagger.multibindings.ClassKey
import com.oleshchuk.teamties.core.essentials.resources.StringProvider

@Module
@InstallIn(SingletonComponent::class)
internal interface DirectoryModule {

    @Binds
    fun bindDirectoryRepository(impl: DirectoryRepositoryImpl): DirectoryRepository

    @Binds
    @IntoMap
    @ClassKey(DirectoryStringProvider::class)
    fun bindDirectoryStringProvider(impl: DirectoryStringProviderImpl): StringProvider

}
