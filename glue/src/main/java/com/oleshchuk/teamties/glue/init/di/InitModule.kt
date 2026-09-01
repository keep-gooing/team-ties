package com.oleshchuk.teamties.glue.init.di

import com.oleshchuk.teamties.feature.init.domain.repositories.AuthRepository
import com.oleshchuk.teamties.feature.init.domain.repositories.KeyFeaturesRepository
import com.oleshchuk.teamties.glue.init.InitAuthRepository
import com.oleshchuk.teamties.glue.init.InitKeyFeaturesRepository
import com.oleshchuk.teamties.glue.init.mappers.KeyFeatureMapper
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface InitModule {

    @Binds
    fun bindAuthRepository(impl: InitAuthRepository): AuthRepository

    @Binds
    fun bindKeyFeaturesRepository(impl: InitKeyFeaturesRepository): KeyFeaturesRepository

    @Binds
    fun bindKeyFeatureMapper(impl: KeyFeatureMapper.Default): KeyFeatureMapper

}
