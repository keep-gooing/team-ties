package com.oleshchuk.teamties.data.chats.remote

import com.oleshchuk.teamties.data.chats.entities.DataAttachment
import com.oleshchuk.teamties.data.chats.entities.DataMessage
import com.oleshchuk.teamties.data.chats.remote.dto.RoomEventDto

internal const val MESSAGE_EVENT_TYPE = "m.room.message"
internal const val IMAGE_MESSAGE_TYPE = "m.image"
internal const val FILE_MESSAGE_TYPE = "m.file"
private val MEDIA_MESSAGE_TYPES = setOf(IMAGE_MESSAGE_TYPE, FILE_MESSAGE_TYPE, "m.video", "m.audio")
private const val MEMBER_EVENT_TYPE = "m.room.member"
private const val ROOM_NAME_EVENT_TYPE = "m.room.name"
private val JOINED_OR_INVITED = setOf("join", "invite")

private fun String.toReadableUserId(): String {
    return removePrefix("@").substringBefore(':').ifBlank { this }
}

internal fun List<RoomEventDto>.directChatRank(
    currentUserId: String,
    otherUserId: String,
    ignoredUserIds: Set<String> = emptySet(),
): Int? {
    val memberships = filter { it.type == MEMBER_EVENT_TYPE && it.content?.membership in JOINED_OR_INVITED }
        .mapNotNull { event -> event.stateKey?.let { it to event.content?.membership } }
        .filter { (userId, _) -> userId !in ignoredUserIds }
        .toMap()
    if (memberships.keys != setOf(currentUserId, otherUserId)) return null
    return if (memberships[otherUserId] == "join") 0 else 1
}

internal fun List<RoomEventDto>.resolveChatTitle(
    currentUserId: String,
    ignoredUserIds: Set<String> = emptySet(),
): String? {
    firstOrNull { it.type == ROOM_NAME_EVENT_TYPE }
        ?.content?.name
        ?.takeIf { it.isNotBlank() }
        ?.let { return it.trim() }

    val others = filter {
        it.type == MEMBER_EVENT_TYPE &&
            it.content?.membership in JOINED_OR_INVITED &&
            it.stateKey != null &&
            it.stateKey != currentUserId &&
            it.stateKey !in ignoredUserIds
    }
        .sortedWith(compareBy({ if (it.content?.membership == "join") 0 else 1 }, { it.stateKey }))
        .map { member ->
            member.content?.displayname?.takeIf { it.isNotBlank() }
                ?: member.stateKey.orEmpty().toReadableUserId()
        }
    return when (others.size) {
        0 -> null
        1 -> others[0]
        2 -> "${others[0]} and ${others[1]}"
        else -> "${others[0]} and ${others.size - 1} others"
    }
}

internal fun RoomEventDto.toDataMessage(currentUserId: String): DataMessage? {
    val body = content?.body ?: return null
    val sender = sender ?: return null
    return DataMessage(
        id = eventId ?: "$sender-$originServerTs",
        sender = sender.toReadableUserId(),
        body = body,
        sentAt = originServerTs,
        isMine = sender == currentUserId,
        attachment = toDataAttachment(),
    )
}

private fun RoomEventDto.toDataAttachment(): DataAttachment? {
    val content = content ?: return null
    if (content.msgtype !in MEDIA_MESSAGE_TYPES) return null
    val url = content.url?.takeIf { it.startsWith("mxc://") } ?: return null
    return DataAttachment(
        isImage = content.msgtype == IMAGE_MESSAGE_TYPE,
        mxcUri = url,
        name = content.body.orEmpty().ifBlank { url.substringAfterLast('/') },
        mimeType = content.info?.mimetype,
        sizeBytes = content.info?.size,
        width = content.info?.w,
        height = content.info?.h,
    )
}
