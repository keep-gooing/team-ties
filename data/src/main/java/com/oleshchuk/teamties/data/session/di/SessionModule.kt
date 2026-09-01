package com.oleshchuk.teamties.data.session.di

import com.oleshchuk.teamties.core.data.network.interceptors.AuthTokenProvider
import com.oleshchuk.teamties.data.SessionManager
import com.oleshchuk.teamties.data.SessionProvider
import com.oleshchuk.teamties.data.session.SessionManagerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface SessionModule {

    @Binds
    fun bindSessionProvider(impl: SessionManagerImpl): SessionProvider

    @Binds
    fun bindSessionManager(impl: SessionManagerImpl): SessionManager

    @Binds
    fun bindAuthTokenProvider(impl: SessionManagerImpl): AuthTokenProvider

}
