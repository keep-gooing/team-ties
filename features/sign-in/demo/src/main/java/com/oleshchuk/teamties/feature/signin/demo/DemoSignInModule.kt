package com.oleshchuk.teamties.feature.signin.demo

import com.oleshchuk.teamties.feature.signin.domain.repositories.LocalTokenRepository
import com.oleshchuk.teamties.feature.signin.domain.repositories.SignInRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface DemoSignInModule {

    @Binds
    fun bindLocalTokenRepository(impl: DemoLocalTokenRepository): LocalTokenRepository

    @Binds
    fun bindSignInRepository(impl: DemoSignInRepository): SignInRepository

}
