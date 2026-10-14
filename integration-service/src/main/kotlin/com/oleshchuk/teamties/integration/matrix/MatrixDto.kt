package com.oleshchuk.teamties.integration.matrix

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class LoginRequest(
    val type: String = "m.login.password",
    val identifier: LoginIdentifier,
    val password: String,
    @SerialName("initial_device_display_name")
    val initialDeviceDisplayName: String = "Corporate Integration Bot",
)

@Serializable
data class LoginIdentifier(
    val type: String = "m.id.user",
    val user: String,
)

@Serializable
data class LoginResponse(
    @SerialName("user_id") val userId: String,
    @SerialName("access_token") val accessToken: String,
    @SerialName("device_id") val deviceId: String? = null,
)

@Serializable
data class SendMessageRequest(
    val msgtype: String = "m.text",
    val body: String,
)

@Serializable
data class SendMessageResponse(
    @SerialName("event_id") val eventId: String,
)

@Serializable
data class JoinedRoomsResponse(
    @SerialName("joined_rooms") val joinedRooms: List<String> = emptyList(),
)

@Serializable
data class InviteSyncResponse(
    val rooms: SyncRooms = SyncRooms(),
)

@Serializable
data class SyncRooms(
    val invite: Map<String, JsonObject> = emptyMap(),
)
