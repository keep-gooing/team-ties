package com.oleshchuk.teamties.feature.chats.demo

import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DemoChatsModule {

    @Binds
    fun bindChatsRepository(impl: DemoChatsRepository): ChatsRepository

}
