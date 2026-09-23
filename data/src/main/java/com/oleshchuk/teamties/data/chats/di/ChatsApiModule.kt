package com.oleshchuk.teamties.data.chats.di

import com.oleshchuk.teamties.data.chats.remote.ChatsApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ChatsApiModule {

    /** Uses the default (Matrix) Retrofit instance, not the integration one. */
    @Provides
    @Singleton
    fun provideChatsApi(retrofit: Retrofit): ChatsApi {
        return retrofit.create()
    }

}
