package com.oleshchuk.teamties.data.chats.remote.dto

import kotlinx.serialization.Serializable

/**
 * Minimal subset of the Matrix `GET /sync` response that the chat list needs.
 * Unknown keys are ignored by the shared [kotlinx.serialization.json.Json]
 * configuration, so only the fields used here are declared.
 */
@Serializable
internal data class SyncResponseDto(
    val nextBatch: String? = null,
    val rooms: SyncRoomsDto? = null,
)

@Serializable
internal data class SyncRoomsDto(
    val join: Map<String, JoinedRoomDto> = emptyMap(),
)

@Serializable
internal data class JoinedRoomDto(
    val state: EventBatchDto? = null,
    val timeline: EventBatchDto? = null,
    val unreadNotifications: UnreadNotificationsDto? = null,
)

@Serializable
internal data class EventBatchDto(
    val events: List<RoomEventDto> = emptyList(),
)

@Serializable
internal data class RoomEventDto(
    val type: String = "",
    val sender: String? = null,
    val stateKey: String? = null,
    val eventId: String? = null,
    val originServerTs: Long = 0L,
    val content: EventContentDto? = null,
)

/**
 * Union of the few `content` shapes we read: `m.room.message` (body/msgtype),
 * `m.room.name` (name) and `m.room.member` (displayname/membership).
 */
@Serializable
internal data class EventContentDto(
    val body: String? = null,
    val msgtype: String? = null,
    val name: String? = null,
    val displayname: String? = null,
    val membership: String? = null,
)

@Serializable
internal data class UnreadNotificationsDto(
    val notificationCount: Int = 0,
)
