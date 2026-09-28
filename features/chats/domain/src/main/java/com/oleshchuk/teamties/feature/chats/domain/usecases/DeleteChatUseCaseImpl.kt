package com.oleshchuk.teamties.feature.chats.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.DeleteChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import javax.inject.Inject

internal class DeleteChatUseCaseImpl @Inject constructor(
    private val chatsRepository: ChatsRepository,
) : DeleteChatUseCase {

    override suspend fun invoke(chatId: Id) {
        chatsRepository.deleteChat(chatId)
    }

}
