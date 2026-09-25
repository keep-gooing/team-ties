package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.chats.entities.DataChatAppearance

interface ChatAppearanceDataRepository {

    suspend fun getAppearance(roomId: String): DataChatAppearance?

    suspend fun saveAppearance(roomId: String, appearance: DataChatAppearance)

}
