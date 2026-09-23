package com.oleshchuk.teamties.data.chats.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class CreateRoomRequestDto(
    val invite: List<String>,
    val isDirect: Boolean = true,
    val preset: String = "trusted_private_chat",
)

@Serializable
internal data class CreateRoomResponseDto(
    val roomId: String,
)

/** Authoritative membership list, unlike the cached initial `/sync`. */
@Serializable
internal data class JoinedRoomsResponseDto(
    val joinedRooms: List<String> = emptyList(),
)

/** `m.room.member` events of a room, including invited-but-not-joined people. */
@Serializable
internal data class RoomMembersResponseDto(
    val chunk: List<RoomEventDto> = emptyList(),
)

@Serializable
internal data class MessagesResponseDto(
    val chunk: List<RoomEventDto> = emptyList(),
)

@Serializable
internal data class SendMessageRequestDto(
    val body: String,
    val msgtype: String = "m.text",
)

@Serializable
internal data class SendMessageResponseDto(
    val eventId: String? = null,
)

@Serializable
internal data class WhoAmIResponseDto(
    val userId: String,
)
