package com.oleshchuk.teamties.data.chats.di

import com.oleshchuk.teamties.data.ChatAppearanceDataRepository
import com.oleshchuk.teamties.data.ChatsDataRepository
import com.oleshchuk.teamties.data.chats.ChatAppearanceDataRepositoryImpl
import com.oleshchuk.teamties.data.chats.ChatsDataRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface ChatsDataModule {

    @Binds
    fun bindChatsDataRepository(impl: ChatsDataRepositoryImpl): ChatsDataRepository

    @Binds
    fun bindChatAppearanceDataRepository(
        impl: ChatAppearanceDataRepositoryImpl,
    ): ChatAppearanceDataRepository

}
