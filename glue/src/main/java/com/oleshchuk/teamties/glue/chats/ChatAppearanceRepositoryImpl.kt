package com.oleshchuk.teamties.glue.chats

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.ChatAppearanceDataRepository
import com.oleshchuk.teamties.data.chats.entities.DataChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatAppearanceRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ChatAppearanceRepositoryImpl @Inject constructor(
    private val dataRepository: ChatAppearanceDataRepository,
) : ChatAppearanceRepository {

    override suspend fun getAppearance(chatId: Id): ChatAppearance {
        val data = dataRepository.getAppearance(chatId.value) ?: return ChatAppearance.Default
        return ChatAppearance(
            themeKey = data.theme,
            wallpaperKey = data.wallpaper,
            bubbleColorKey = data.bubbleColor,
        )
    }

    override suspend fun saveAppearance(chatId: Id, appearance: ChatAppearance) {
        dataRepository.saveAppearance(
            roomId = chatId.value,
            appearance = DataChatAppearance(
                theme = appearance.themeKey,
                wallpaper = appearance.wallpaperKey,
                bubbleColor = appearance.bubbleColorKey,
            ),
        )
    }

}
