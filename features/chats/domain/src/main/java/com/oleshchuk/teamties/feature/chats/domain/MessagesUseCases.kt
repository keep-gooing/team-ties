package com.oleshchuk.teamties.feature.chats.domain

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.entities.Message

interface GetMessagesUseCase {

    suspend operator fun invoke(chatId: Id): List<Message>

}

interface SendMessageUseCase {

    suspend operator fun invoke(chatId: Id, text: String, clientId: String)

}

interface SendAttachmentUseCase {

    suspend operator fun invoke(chatId: Id, contentUri: String, clientId: String)

}

interface ResolveAttachmentUseCase {

    suspend operator fun invoke(attachment: Attachment): String

}

interface GetChatAppearanceUseCase {

    suspend operator fun invoke(chatId: Id): ChatAppearance

}

interface SaveChatAppearanceUseCase {

    suspend operator fun invoke(chatId: Id, appearance: ChatAppearance)

}

interface RefreshChatsUseCase {

    suspend operator fun invoke()

}

interface StartChatUseCase {

    suspend operator fun invoke(userId: Id): Id

}
