package com.oleshchuk.teamties.feature.signup.domain.di

import com.oleshchuk.teamties.feature.signup.domain.validators.NewAccountValidator
import com.oleshchuk.teamties.feature.signup.domain.validators.NewAccountValidatorImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface ValidatorModule {

    @Binds
    fun bindSignUpUseCase(impl: NewAccountValidatorImpl): NewAccountValidator

}
