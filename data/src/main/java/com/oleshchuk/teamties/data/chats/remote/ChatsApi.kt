package com.oleshchuk.teamties.data.chats.remote

import com.oleshchuk.teamties.data.chats.remote.dto.CreateRoomRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.CreateRoomResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.InviteRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.JoinedRoomsResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.MessagesResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.RoomMembersResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMediaMessageRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMessageRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMessageResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.SyncResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.UploadResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.WhoAmIResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.RoomEventDto
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

internal interface ChatsApi {

    @GET("account/whoami")
    suspend fun whoAmI(): WhoAmIResponseDto

    @GET("sync")
    suspend fun sync(
        @Query("timeout") timeout: Int = 0,
    ): SyncResponseDto

    @GET("joined_rooms")
    suspend fun joinedRooms(): JoinedRoomsResponseDto

    @GET("rooms/{roomId}/members")
    suspend fun getMembers(
        @Path("roomId") roomId: String,
    ): RoomMembersResponseDto

    @GET("rooms/{roomId}/state")
    suspend fun getState(
        @Path("roomId") roomId: String,
    ): List<RoomEventDto>

    @POST("createRoom")
    suspend fun createRoom(
        @Body body: CreateRoomRequestDto,
    ): CreateRoomResponseDto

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

    @PUT("rooms/{roomId}/send/m.room.message/{txnId}")
    suspend fun sendMediaMessage(
        @Path("roomId") roomId: String,
        @Path("txnId") txnId: String,
        @Body body: SendMediaMessageRequestDto,
    ): SendMessageResponseDto

    @POST("/_matrix/media/v3/upload")
    suspend fun upload(
        @Query("filename") fileName: String,
        @Body body: RequestBody,
    ): UploadResponseDto

    @Streaming
    @GET("/_matrix/client/v1/media/download/{serverName}/{mediaId}")
    suspend fun download(
        @Path("serverName") serverName: String,
        @Path("mediaId") mediaId: String,
    ): ResponseBody

    @Streaming
    @GET("/_matrix/media/v3/download/{serverName}/{mediaId}")
    suspend fun downloadLegacy(
        @Path("serverName") serverName: String,
        @Path("mediaId") mediaId: String,
    ): ResponseBody

    @POST("rooms/{roomId}/invite")
    suspend fun invite(
        @Path("roomId") roomId: String,
        @Body body: InviteRequestDto,
    )

    @POST("rooms/{roomId}/leave")
    suspend fun leaveRoom(
        @Path("roomId") roomId: String,
        @Body body: Map<String, String> = emptyMap(),
    )

    @POST("rooms/{roomId}/forget")
    suspend fun forgetRoom(
        @Path("roomId") roomId: String,
        @Body body: Map<String, String> = emptyMap(),
    )

}
