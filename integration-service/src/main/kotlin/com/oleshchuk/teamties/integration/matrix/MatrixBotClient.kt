package com.oleshchuk.teamties.integration.matrix

import com.oleshchuk.teamties.integration.config.MatrixConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.http.isSuccess
import kotlinx.serialization.json.JsonObject
import org.slf4j.LoggerFactory
import java.util.concurrent.atomic.AtomicReference

class MatrixBotClient(
    private val client: HttpClient,
    private val config: MatrixConfig,
) {
    private val log = LoggerFactory.getLogger(MatrixBotClient::class.java)
    private val accessToken = AtomicReference<String?>(null)
    private val txnCounter = java.util.concurrent.atomic.AtomicLong(System.currentTimeMillis())

    val isLoggedIn: Boolean get() = accessToken.get() != null

    suspend fun login(): String {
        require(config.isConfigured) { "Matrix bot is not configured (set MATRIX_BASE_URL, BOT_USER, BOT_PASSWORD)" }

        val response = client.post("${config.baseUrl}/_matrix/client/v3/login") {
            contentType(ContentType.Application.Json)
            setBody(
                LoginRequest(
                    identifier = LoginIdentifier(user = config.botUser),
                    password = config.botPassword,
                )
            )
        }
        if (!response.status.isSuccess()) {
            throw MatrixException("Bot login failed: ${response.status}")
        }
        val body = response.body<LoginResponse>()
        accessToken.set(body.accessToken)
        log.info("Matrix bot logged in as {}", body.userId)
        return body.userId
    }

    suspend fun searchMessages(query: String): List<MatrixMessage> {
        val token = accessToken.get() ?: run { login(); accessToken.get()!! }
        val response = client.post("${config.baseUrl}/_matrix/client/v3/search") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(
                MatrixSearchRequest(
                    searchCategories = SearchCategories(
                        roomEvents = RoomEventsCriteria(searchTerm = query)
                    )
                )
            )
        }
        if (!response.status.isSuccess()) {
            throw MatrixException("Message search failed: ${response.status}")
        }
        return response.body<MatrixSearchResponse>()
            .searchCategories.roomEvents.results
            .mapNotNull { item ->
                val event = item.result ?: return@mapNotNull null
                val body = event.content?.body ?: return@mapNotNull null
                MatrixMessage(
                    roomId = event.roomId.orEmpty(),
                    eventId = event.eventId.orEmpty(),
                    sender = event.sender.orEmpty(),
                    body = body,
                )
            }
    }

    suspend fun canJoin(roomId: String): Boolean {
        val token = accessToken.get() ?: run { login(); accessToken.get()!! }
        val joined = client.get("${config.baseUrl}/_matrix/client/v3/joined_rooms") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        if (!joined.status.isSuccess()) {
            throw MatrixException("Joined rooms lookup failed: ${joined.status}")
        }
        if (roomId in joined.body<JoinedRoomsResponse>().joinedRooms) return true

        val sync = client.get("${config.baseUrl}/_matrix/client/v3/sync") {
            header(HttpHeaders.Authorization, "Bearer $token")
            parameter("timeout", 0)
            parameter("filter", INVITES_ONLY_FILTER)
        }
        if (!sync.status.isSuccess()) {
            throw MatrixException("Invite lookup failed: ${sync.status}")
        }
        return roomId in sync.body<InviteSyncResponse>().rooms.invite
    }

    suspend fun joinRoom(roomId: String) {
        val token = accessToken.get() ?: run { login(); accessToken.get()!! }
        val response = client.post("${config.baseUrl}/_matrix/client/v3/join/${roomId.encodeURLPathPart()}") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(JsonObject(emptyMap()))
        }
        if (!response.status.isSuccess()) {
            throw MatrixException("Join room failed: ${response.status}")
        }
    }

    suspend fun sendMessage(roomId: String, text: String): String {
        val token = accessToken.get() ?: run { login(); accessToken.get()!! }
        val txnId = txnCounter.incrementAndGet().toString()
        val encodedRoom = roomId.encodeURLPathPart()

        val response = client.put(
            "${config.baseUrl}/_matrix/client/v3/rooms/$encodedRoom/send/m.room.message/$txnId"
        ) {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(SendMessageRequest(body = text))
        }
        if (!response.status.isSuccess()) {
            throw MatrixException("Send message failed: ${response.status}")
        }
        return response.body<SendMessageResponse>().eventId
    }
}

private const val INVITES_ONLY_FILTER =
    """{"presence":{"types":[]},"account_data":{"types":[]},"room":{"timeline":{"limit":0},"state":{"types":[]},"ephemeral":{"types":[]},"account_data":{"types":[]}}}"""

class MatrixException(message: String) : RuntimeException(message)
