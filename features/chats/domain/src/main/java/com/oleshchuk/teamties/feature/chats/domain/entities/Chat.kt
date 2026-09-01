package com.oleshchuk.teamties.feature.chats.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource

/**
 * Represents a basic information of user chat.
 */
interface Chat {

    /**
     * Internal Chat Id
     */
    val id: Id

    /**
     * Title of the chat (e.g. username or group chat name)
     */
    val title: String

    /**
     * Avatar of the chat (if any)
     */
    val imageSource: ImageSource

    /**
     * Last message, sent within the chat.
     */
    val lastMessage: String?

    /**
     * Total count of unread messages within the chat.
     */
    val unreadMessageCount: Int

    data class Default(
        override val id: Id,
        override val title: String,
        override val imageSource: ImageSource = ImageSource.Empty,
        override val lastMessage: String? = null,
        override val unreadMessageCount: Int = 0,
    ) : Chat
}

/**
 * Whether there is at least one unread message in the chat.
 */
val Chat.hasUnreadMessages: Boolean get() = unreadMessageCount > 0
