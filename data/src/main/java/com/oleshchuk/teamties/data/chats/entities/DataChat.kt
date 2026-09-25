package com.oleshchuk.teamties.data.chats.entities

data class DataChat(
    val roomId: String,
    val title: String,
    val lastMessage: String?,
    val unreadCount: Int,
    val lastActivityAt: Long,
)

data class DataMessage(
    val id: String,
    val sender: String,
    val body: String,
    val sentAt: Long,
    val isMine: Boolean,
    val attachment: DataAttachment? = null,
)

data class DataAttachment(
    val isImage: Boolean,
    val mxcUri: String,
    val name: String,
    val mimeType: String?,
    val sizeBytes: Long?,
    val width: Int?,
    val height: Int?,
)
