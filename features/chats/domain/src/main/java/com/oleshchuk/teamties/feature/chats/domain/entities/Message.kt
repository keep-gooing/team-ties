package com.oleshchuk.teamties.feature.chats.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

/**
 * A single message within a chat.
 */
data class Message(
    val id: Id,
    /** Display name of the author, e.g. `alice`. */
    val sender: String,
    val text: String,
    val sentAt: Long,
    /** Whether the message was sent by the signed-in user. */
    val isMine: Boolean,
)
