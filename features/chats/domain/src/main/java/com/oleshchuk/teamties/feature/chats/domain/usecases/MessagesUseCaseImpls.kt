package com.oleshchuk.teamties.feature.chats.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.GetChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetMessagesUseCase
import com.oleshchuk.teamties.feature.chats.domain.RefreshChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.ResolveAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SaveChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendMessageUseCase
import com.oleshchuk.teamties.feature.chats.domain.StartChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatAppearanceRepository
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import com.oleshchuk.teamties.feature.chats.domain.repositories.MessagesRepository
import javax.inject.Inject

internal class GetMessagesUseCaseImpl @Inject constructor(
    private val repository: MessagesRepository,
) : GetMessagesUseCase {

    override suspend fun invoke(chatId: Id): List<Message> {
        return repository.getMessages(chatId)
    }

}

internal class SendMessageUseCaseImpl @Inject constructor(
    private val repository: MessagesRepository,
) : SendMessageUseCase {

    override suspend fun invoke(chatId: Id, text: String, clientId: String) {
        repository.sendMessage(chatId, text, clientId)
    }

}

internal class SendAttachmentUseCaseImpl @Inject constructor(
    private val repository: MessagesRepository,
) : SendAttachmentUseCase {

    override suspend fun invoke(chatId: Id, contentUri: String, clientId: String) {
        repository.sendAttachment(chatId, contentUri, clientId)
    }

}

internal class ResolveAttachmentUseCaseImpl @Inject constructor(
    private val repository: MessagesRepository,
) : ResolveAttachmentUseCase {

    override suspend fun invoke(attachment: Attachment): String {
        return repository.resolveAttachment(attachment)
    }

}

internal class GetChatAppearanceUseCaseImpl @Inject constructor(
    private val repository: ChatAppearanceRepository,
) : GetChatAppearanceUseCase {

    override suspend fun invoke(chatId: Id): ChatAppearance {
        return repository.getAppearance(chatId)
    }

}

internal class SaveChatAppearanceUseCaseImpl @Inject constructor(
    private val repository: ChatAppearanceRepository,
) : SaveChatAppearanceUseCase {

    override suspend fun invoke(chatId: Id, appearance: ChatAppearance) {
        repository.saveAppearance(chatId, appearance)
    }

}

internal class RefreshChatsUseCaseImpl @Inject constructor(
    private val repository: ChatsRepository,
) : RefreshChatsUseCase {

    override suspend fun invoke() {
        repository.refreshChats()
    }

}

internal class StartChatUseCaseImpl @Inject constructor(
    private val repository: ChatsRepository,
) : StartChatUseCase {

    override suspend fun invoke(userId: Id): Id {
        return repository.startDirectChat(userId)
    }

}
