package com.oleshchuk.teamties.feature.signin.domain.di

import com.oleshchuk.teamties.feature.signin.domain.SignInUseCase
import com.oleshchuk.teamties.feature.signin.domain.SignOutUseCase
import com.oleshchuk.teamties.feature.signin.domain.usecases.SignInUseCaseImpl
import com.oleshchuk.teamties.feature.signin.domain.usecases.SignOutUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface UseCasesModule {

    @Binds
    fun bindSignInUseCase(impl: SignInUseCaseImpl): SignInUseCase

    @Binds
    fun bindSignOutUseCase(impl: SignOutUseCaseImpl): SignOutUseCase

}
