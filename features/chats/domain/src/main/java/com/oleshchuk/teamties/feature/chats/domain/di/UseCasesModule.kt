package com.oleshchuk.teamties.feature.chats.domain.di

import com.oleshchuk.teamties.feature.chats.domain.DeleteChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetMessagesUseCase
import com.oleshchuk.teamties.feature.chats.domain.RefreshChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.ResolveAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SaveChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendMessageUseCase
import com.oleshchuk.teamties.feature.chats.domain.StartChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.usecases.DeleteChatUseCaseImpl
import com.oleshchuk.teamties.feature.chats.domain.usecases.GetChatAppearanceUseCaseImpl
import com.oleshchuk.teamties.feature.chats.domain.usecases.GetChatsUseCaseImpl
import com.oleshchuk.teamties.feature.chats.domain.usecases.GetMessagesUseCaseImpl
import com.oleshchuk.teamties.feature.chats.domain.usecases.RefreshChatsUseCaseImpl
import com.oleshchuk.teamties.feature.chats.domain.usecases.ResolveAttachmentUseCaseImpl
import com.oleshchuk.teamties.feature.chats.domain.usecases.SaveChatAppearanceUseCaseImpl
import com.oleshchuk.teamties.feature.chats.domain.usecases.SendAttachmentUseCaseImpl
import com.oleshchuk.teamties.feature.chats.domain.usecases.SendMessageUseCaseImpl
import com.oleshchuk.teamties.feature.chats.domain.usecases.StartChatUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface UseCasesModule {

    @Binds
    fun bindGetChatsUseCase(
        impl: GetChatsUseCaseImpl
    ): GetChatsUseCase

    @Binds
    fun bindDeleteChatUseCase(impl: DeleteChatUseCaseImpl): DeleteChatUseCase

    @Binds
    fun bindGetMessagesUseCase(impl: GetMessagesUseCaseImpl): GetMessagesUseCase

    @Binds
    fun bindSendMessageUseCase(impl: SendMessageUseCaseImpl): SendMessageUseCase

    @Binds
    fun bindSendAttachmentUseCase(impl: SendAttachmentUseCaseImpl): SendAttachmentUseCase

    @Binds
    fun bindResolveAttachmentUseCase(impl: ResolveAttachmentUseCaseImpl): ResolveAttachmentUseCase

    @Binds
    fun bindGetChatAppearanceUseCase(impl: GetChatAppearanceUseCaseImpl): GetChatAppearanceUseCase

    @Binds
    fun bindSaveChatAppearanceUseCase(impl: SaveChatAppearanceUseCaseImpl): SaveChatAppearanceUseCase

    @Binds
    fun bindStartChatUseCase(impl: StartChatUseCaseImpl): StartChatUseCase

    @Binds
    fun bindRefreshChatsUseCase(impl: RefreshChatsUseCaseImpl): RefreshChatsUseCase
}
