package com.oleshchuk.teamties.feature.chats.presentation.di

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.chats.presentation.effects.ChatsUserChoices
import com.oleshchuk.teamties.feature.chats.presentation.effects.ChatsUserChoicesImpl
import com.oleshchuk.teamties.feature.chats.presentation.resources.ChatsExceptionLocalizer
import com.oleshchuk.teamties.feature.chats.presentation.resources.ChatsStringProvider
import com.oleshchuk.teamties.feature.chats.presentation.resources.ChatsStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface ChatsStringProviderModule {

    @Binds
    fun bindChatsStringProvider(
        impl: ChatsStringProviderImpl
    ): ChatsStringProvider

    @Binds
    @IntoSet
    fun bindChatsExceptionLocalizer(
        impl: ChatsExceptionLocalizer
    ): ExceptionLocalizer

    @Binds
    fun bindChatsUserChoices(
        impl: ChatsUserChoicesImpl
    ): ChatsUserChoices

}
