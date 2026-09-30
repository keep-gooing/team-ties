package com.oleshchuk.teamties.glue.directory.di

import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import com.oleshchuk.teamties.glue.directory.DirectoryRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DirectoryModule {

    @Binds
    fun bindDirectoryRepository(impl: DirectoryRepositoryImpl): DirectoryRepository

}
