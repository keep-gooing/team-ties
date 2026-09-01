package com.oleshchuk.teamties.feature.chats.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.chats.domain.GetChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import javax.inject.Inject

internal class GetChatsUseCaseImpl @Inject constructor(
    private val repository: ChatsRepository,
) : GetChatsUseCase {

    override fun invoke(): ListContainerFlow<Chat> {
        return repository.getChats()
    }

}
