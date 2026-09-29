package com.oleshchuk.teamties.feature.chats.demo

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatAppearanceRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoChatAppearanceRepository @Inject constructor() : ChatAppearanceRepository {

    private val appearances = mutableMapOf<Id, ChatAppearance>()

    override suspend fun getAppearance(chatId: Id): ChatAppearance {
        return appearances[chatId] ?: ChatAppearance.Default
    }

    override suspend fun saveAppearance(chatId: Id, appearance: ChatAppearance) {
        appearances[chatId] = appearance
    }

}
