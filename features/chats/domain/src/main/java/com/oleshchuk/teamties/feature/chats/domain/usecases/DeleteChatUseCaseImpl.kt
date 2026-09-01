package com.oleshchuk.teamties.feature.chats.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.DeleteChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.effects.ChatsUserChoices
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import javax.inject.Inject

internal class DeleteChatUseCaseImpl @Inject constructor(
    private val chatsRepository: ChatsRepository,
    private val userChoices: ChatsUserChoices,
) : DeleteChatUseCase {

    override suspend fun invoke(chatId: Id) {
        val chat = chatsRepository.getChatById(chatId)
        val isConfirmed = userChoices.confirmChatRemoval(chat)
        if (isConfirmed) {
            chatsRepository.deleteChat(chatId)
        }
    }

}
