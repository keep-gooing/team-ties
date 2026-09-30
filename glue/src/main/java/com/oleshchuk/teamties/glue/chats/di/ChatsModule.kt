package com.oleshchuk.teamties.glue.chats.di

import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatAppearanceRepository
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import com.oleshchuk.teamties.feature.chats.domain.repositories.MessagesRepository
import com.oleshchuk.teamties.glue.chats.ChatAppearanceRepositoryImpl
import com.oleshchuk.teamties.glue.chats.ChatsRepositoryImpl
import com.oleshchuk.teamties.glue.chats.MessagesRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface ChatsModule {

    @Binds
    fun bindChatsRepository(impl: ChatsRepositoryImpl): ChatsRepository

    @Binds
    fun bindMessagesRepository(impl: MessagesRepositoryImpl): MessagesRepository

    @Binds
    fun bindChatAppearanceRepository(impl: ChatAppearanceRepositoryImpl): ChatAppearanceRepository

}
