package com.oleshchuk.teamties.glue.signin.di

import com.oleshchuk.teamties.feature.signin.domain.repositories.LocalTokenRepository
import com.oleshchuk.teamties.feature.signin.domain.repositories.SignInRepository
import com.oleshchuk.teamties.glue.signin.SignInFeatureRepository
import com.oleshchuk.teamties.glue.signin.SignInLocalTokenRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface SignInModule {

    @Binds
    fun bindSignInRepository(impl: SignInFeatureRepository): SignInRepository

    @Binds
    fun bindLocalTokenRepository(impl: SignInLocalTokenRepository): LocalTokenRepository

}
