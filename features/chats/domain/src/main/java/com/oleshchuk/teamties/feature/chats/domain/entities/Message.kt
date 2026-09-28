package com.oleshchuk.teamties.feature.chats.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

data class Message(
    val id: Id,
    val sender: String,
    val text: String,
    val sentAt: Long,
    val isMine: Boolean,
    val attachment: Attachment? = null,
)

data class Attachment(
    val kind: Kind,
    val source: String,
    val name: String,
    val mimeType: String?,
    val sizeBytes: Long?,
    val width: Int? = null,
    val height: Int? = null,
) {

    enum class Kind {
        Image,
        File,
    }

}
