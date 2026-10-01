package com.oleshchuk.teamties.feature.signup.presentation.di

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.signup.presentation.resources.SignUpExceptionLocalizer
import com.oleshchuk.teamties.feature.signup.presentation.resources.SignUpStringProvider
import com.oleshchuk.teamties.feature.signup.presentation.resources.SignUpStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface SignUpStringProviderModule {

    @Binds
    fun bindSignUpStringProvider(
        impl: SignUpStringProviderImpl
    ): SignUpStringProvider

    @Binds
    @IntoSet
    fun bindSignUpExceptionLocalizer(
        impl: SignUpExceptionLocalizer
    ): ExceptionLocalizer

}
