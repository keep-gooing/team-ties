package com.oleshchuk.teamties.feature.signin.presentation.di

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.signin.presentation.resources.SignInExceptionLocalizer
import com.oleshchuk.teamties.feature.signin.presentation.resources.SignInStringProvider
import com.oleshchuk.teamties.feature.signin.presentation.resources.SignInStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface SignInStringProviderModule {

    @Binds
    fun bindSignInStringProvider(
        impl: SignInStringProviderImpl
    ): SignInStringProvider

    @Binds
    @IntoSet
    fun bindSignInExceptionLocalizer(
        impl: SignInExceptionLocalizer
    ): ExceptionLocalizer

}
