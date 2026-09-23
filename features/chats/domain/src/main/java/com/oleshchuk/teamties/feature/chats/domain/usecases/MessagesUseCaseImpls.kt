package com.oleshchuk.teamties.feature.chats.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.GetMessagesUseCase
import com.oleshchuk.teamties.feature.chats.domain.RefreshChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendMessageUseCase
import com.oleshchuk.teamties.feature.chats.domain.StartChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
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

    override suspend fun invoke(chatId: Id, text: String) {
        repository.sendMessage(chatId, text)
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

    override suspend fun invoke(matrixUserId: String): Id {
        return repository.startDirectChat(matrixUserId)
    }

}
