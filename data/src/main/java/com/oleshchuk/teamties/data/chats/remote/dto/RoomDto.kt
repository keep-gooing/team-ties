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

@Serializable
internal data class JoinedRoomsResponseDto(
    val joinedRooms: List<String> = emptyList(),
)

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
internal data class SendMediaMessageRequestDto(
    val body: String,
    val msgtype: String,
    val url: String,
    val info: MediaInfoDto,
)

@Serializable
internal data class UploadResponseDto(
    val contentUri: String,
)

@Serializable
internal data class SendMessageResponseDto(
    val eventId: String? = null,
)

@Serializable
internal data class WhoAmIResponseDto(
    val userId: String,
)

@Serializable
internal data class InviteRequestDto(
    val userId: String,
)
