package com.oleshchuk.teamties.data.versioning.di

import com.oleshchuk.teamties.data.VersioningDataRepository
import com.oleshchuk.teamties.data.versioning.VersioningDataRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface VersioningModule {

    @Binds
    fun bindVersioningRepository(impl: VersioningDataRepositoryImpl): VersioningDataRepository

}
