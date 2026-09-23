package com.oleshchuk.teamties.data.chats.remote

import com.oleshchuk.teamties.data.chats.remote.dto.CreateRoomRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.CreateRoomResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.JoinedRoomsResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.MessagesResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.RoomMembersResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMessageRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMessageResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.SyncResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.WhoAmIResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Matrix Client-Server API calls backing the chat list and chat rooms.
 * Relative to `NetworkConfig.baseUrl` (`.../_matrix/client/v3/`); the
 * access token is attached by the shared auth interceptor.
 */
internal interface ChatsApi {

    /** Who the stored access token belongs to (used to mark own messages). */
    @GET("account/whoami")
    suspend fun whoAmI(): WhoAmIResponseDto

    /**
     * One-shot sync: joined rooms with their state, latest timeline events and
     * unread counters. `timeout=0` returns immediately instead of long-polling.
     */
    @GET("sync")
    suspend fun sync(
        @Query("timeout") timeout: Int = 0,
    ): SyncResponseDto

    /**
     * The rooms the user is really in. `/sync` is served from a cache and can
     * still list rooms that were left, so membership is taken from here.
     */
    @GET("joined_rooms")
    suspend fun joinedRooms(): JoinedRoomsResponseDto

    /** All membership events of a room (joined and invited alike). */
    @GET("rooms/{roomId}/members")
    suspend fun getMembers(
        @Path("roomId") roomId: String,
    ): RoomMembersResponseDto

    /** Creates a direct-message room with [CreateRoomRequestDto.invite]. */
    @POST("createRoom")
    suspend fun createRoom(
        @Body body: CreateRoomRequestDto,
    ): CreateRoomResponseDto

    /** Message history, newest first when `dir=b`. */
    @GET("rooms/{roomId}/messages")
    suspend fun getMessages(
        @Path("roomId") roomId: String,
        @Query("dir") dir: String = "b",
        @Query("limit") limit: Int = 50,
    ): MessagesResponseDto

    @PUT("rooms/{roomId}/send/m.room.message/{txnId}")
    suspend fun sendMessage(
        @Path("roomId") roomId: String,
        @Path("txnId") txnId: String,
        @Body body: SendMessageRequestDto,
    ): SendMessageResponseDto

    @POST("rooms/{roomId}/leave")
    suspend fun leaveRoom(
        @Path("roomId") roomId: String,
        @Body body: Map<String, String> = emptyMap(),
    )

    /** Removes the left room from the user's history entirely. */
    @POST("rooms/{roomId}/forget")
    suspend fun forgetRoom(
        @Path("roomId") roomId: String,
        @Body body: Map<String, String> = emptyMap(),
    )

}
