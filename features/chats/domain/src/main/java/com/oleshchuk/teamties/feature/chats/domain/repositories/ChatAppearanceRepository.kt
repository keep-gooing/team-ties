package com.oleshchuk.teamties.feature.chats.domain.repositories

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance

interface ChatAppearanceRepository {

    suspend fun getAppearance(chatId: Id): ChatAppearance

    suspend fun saveAppearance(chatId: Id, appearance: ChatAppearance)

}
