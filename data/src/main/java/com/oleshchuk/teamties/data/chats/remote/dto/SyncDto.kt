package com.oleshchuk.teamties.data.chats.remote.dto

import kotlinx.serialization.Serializable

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

@Serializable
internal data class EventContentDto(
    val body: String? = null,
    val msgtype: String? = null,
    val name: String? = null,
    val displayname: String? = null,
    val membership: String? = null,
    val url: String? = null,
    val info: MediaInfoDto? = null,
)

@Serializable
internal data class MediaInfoDto(
    val mimetype: String? = null,
    val size: Long? = null,
    val w: Int? = null,
    val h: Int? = null,
)

@Serializable
internal data class UnreadNotificationsDto(
    val notificationCount: Int = 0,
)
