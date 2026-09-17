package com.oleshchuk.teamties.data.directory.di

import com.oleshchuk.teamties.data.DirectoryDataRepository
import com.oleshchuk.teamties.data.directory.DirectoryDataRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DirectoryModule {

    @Binds
    fun bindDirectoryDataRepository(impl: DirectoryDataRepositoryImpl): DirectoryDataRepository

}
