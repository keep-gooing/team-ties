package com.oleshchuk.teamties.data.chats.remote

import com.oleshchuk.teamties.data.chats.entities.DataMessage
import com.oleshchuk.teamties.data.chats.remote.dto.RoomEventDto

internal const val MESSAGE_EVENT_TYPE = "m.room.message"
private const val MEMBER_EVENT_TYPE = "m.room.member"
private val JOINED_OR_INVITED = setOf("join", "invite")

/** `@alice:localhost` -> `alice`, so DM titles read like names. */
private fun String.toReadableUserId(): String {
    return removePrefix("@").substringBefore(':').ifBlank { this }
}

/**
 * Members of a room as reported by `/rooms/{id}/members`, keeping everybody who
 * is in it or was invited to it.
 */
internal fun List<RoomEventDto>.memberIdsFromEvents(): Set<String> {
    return filter { it.type == MEMBER_EVENT_TYPE && it.content?.membership in JOINED_OR_INVITED }
        .mapNotNull { it.stateKey }
        .toSet()
}

/**
 * Title of a direct chat: the display name of the other participant, falling
 * back to the readable part of their user id. `null` when the room holds
 * nobody but the current user.
 */
internal fun List<RoomEventDto>.resolveDirectChatTitle(currentUserId: String): String? {
    val other = filter {
        it.type == MEMBER_EVENT_TYPE &&
            it.content?.membership in JOINED_OR_INVITED &&
            it.stateKey != null &&
            it.stateKey != currentUserId
    }
        // Prefer somebody who actually joined over somebody merely invited.
        .minByOrNull { if (it.content?.membership == "join") 0 else 1 }
        ?: return null
    val displayName = other.content?.displayname?.takeIf { it.isNotBlank() }
    return displayName ?: other.stateKey.orEmpty().toReadableUserId()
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
    )
}
