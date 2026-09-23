package com.oleshchuk.teamties.data.chats.entities

/**
 * Data-layer representation of a joined Matrix room shown in the chat list.
 */
data class DataChat(
    val roomId: String,
    val title: String,
    val lastMessage: String?,
    val unreadCount: Int,
    val lastActivityAt: Long,
)

/**
 * A single `m.room.message` event within a room.
 */
data class DataMessage(
    val id: String,
    val sender: String,
    val body: String,
    val sentAt: Long,
    val isMine: Boolean,
)
