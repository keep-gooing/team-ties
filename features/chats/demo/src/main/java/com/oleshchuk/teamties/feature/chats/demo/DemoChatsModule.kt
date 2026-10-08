package com.oleshchuk.teamties.feature.chats.demo

import com.oleshchuk.teamties.core.demo.DemoRoomBot
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatAppearanceRepository
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import com.oleshchuk.teamties.feature.chats.domain.repositories.MessagesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DemoChatsModule {

    @Binds
    fun bindChatsRepository(impl: DemoChatsRepository): ChatsRepository

    @Binds
    fun bindMessagesRepository(impl: DemoMessagesRepository): MessagesRepository

    @Binds
    fun bindDemoRoomBot(impl: DemoConversationStore): DemoRoomBot

    @Binds
    fun bindChatAppearanceRepository(impl: DemoChatAppearanceRepository): ChatAppearanceRepository

}
