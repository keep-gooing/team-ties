package com.oleshchuk.teamties.feature.init.domain.di

import com.oleshchuk.teamties.feature.init.domain.IsAuthorizedUseCase
import com.oleshchuk.teamties.feature.init.domain.ShowKeyFeatureUseCase
import com.oleshchuk.teamties.feature.init.domain.usecases.IsAuthorizedUseCaseImpl
import com.oleshchuk.teamties.feature.init.domain.usecases.ShowKeyFeatureUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface UseCasesModule {

    @Binds
    fun bindIsAuthorizedUseCase(
        impl: IsAuthorizedUseCaseImpl
    ): IsAuthorizedUseCase

    @Binds
    fun bindShowKeyFeatureUseCase(
        impl: ShowKeyFeatureUseCaseImpl
    ): ShowKeyFeatureUseCase

}
