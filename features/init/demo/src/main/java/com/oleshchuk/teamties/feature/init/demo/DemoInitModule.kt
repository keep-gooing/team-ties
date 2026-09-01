package com.oleshchuk.teamties.feature.init.demo

import com.oleshchuk.teamties.feature.init.domain.repositories.AuthRepository
import com.oleshchuk.teamties.feature.init.domain.repositories.KeyFeaturesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface DemoInitModule {

    @Binds
    fun bindAuthRepository(impl: DemoAuthRepository): AuthRepository

    @Binds
    fun bindKeyFeaturesRepository(impl: DemoKeyFeaturesRepository): KeyFeaturesRepository

}
