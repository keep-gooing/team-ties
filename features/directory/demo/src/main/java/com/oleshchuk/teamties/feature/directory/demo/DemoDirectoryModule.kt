package com.oleshchuk.teamties.feature.directory.demo

import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DemoDirectoryModule {

    @Binds
    fun bindDirectoryRepository(impl: DemoDirectoryRepository): DirectoryRepository

}
