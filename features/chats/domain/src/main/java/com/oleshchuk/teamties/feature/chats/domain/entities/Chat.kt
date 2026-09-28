package com.oleshchuk.teamties.feature.chats.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource

interface Chat {

    val id: Id

    val title: String

    val imageSource: ImageSource

    val lastMessage: String?

    val unreadMessageCount: Int

    val lastMessageAt: Long

    data class Default(
        override val id: Id,
        override val title: String,
        override val imageSource: ImageSource = ImageSource.Empty,
        override val lastMessage: String? = null,
        override val unreadMessageCount: Int = 0,
        override val lastMessageAt: Long = 0L,
    ) : Chat
}

val Chat.hasUnreadMessages: Boolean get() = unreadMessageCount > 0
