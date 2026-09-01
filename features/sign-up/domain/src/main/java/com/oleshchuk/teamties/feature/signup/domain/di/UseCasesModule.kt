package com.oleshchuk.teamties.feature.signup.domain.di

import com.oleshchuk.teamties.feature.signup.domain.SignUpUseCase
import com.oleshchuk.teamties.feature.signup.domain.ValidateAccountUseCase
import com.oleshchuk.teamties.feature.signup.domain.usecases.SignUpUseCaseImpl
import com.oleshchuk.teamties.feature.signup.domain.usecases.ValidateAccountUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface UseCasesModule {

    @Binds
    fun bindSignUpUseCase(impl: SignUpUseCaseImpl): SignUpUseCase

    @Binds
    fun bindValidateAccountUseCase(impl: ValidateAccountUseCaseImpl): ValidateAccountUseCase

}
