package com.oleshchuk.teamties.glue.signup.di

import com.oleshchuk.teamties.feature.signup.domain.repositories.CreateAccountRepository
import com.oleshchuk.teamties.feature.signup.domain.repositories.LoginAvailabilityRepository
import com.oleshchuk.teamties.glue.signup.SignUpCreateAccountRepository
import com.oleshchuk.teamties.glue.signup.SignUpLoginAvailabilityRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface SignUpModule {

    @Binds
    fun bindCreateAccountRepository(impl: SignUpCreateAccountRepository): CreateAccountRepository

    @Binds
    fun bindLoginAvailabilityRepository(impl: SignUpLoginAvailabilityRepository): LoginAvailabilityRepository

}
