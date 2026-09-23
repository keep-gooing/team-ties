package com.oleshchuk.teamties.data.chats

import com.oleshchuk.teamties.data.ChatsDataRepository
import com.oleshchuk.teamties.data.chats.entities.DataChat
import com.oleshchuk.teamties.data.chats.entities.DataMessage
import com.oleshchuk.teamties.data.chats.exceptions.ChatsUnavailableDataException
import com.oleshchuk.teamties.data.chats.remote.ChatsApi
import com.oleshchuk.teamties.data.chats.remote.MESSAGE_EVENT_TYPE
import com.oleshchuk.teamties.data.chats.remote.dto.CreateRoomRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMessageRequestDto
import com.oleshchuk.teamties.data.chats.remote.memberIdsFromEvents
import com.oleshchuk.teamties.data.chats.remote.resolveDirectChatTitle
import com.oleshchuk.teamties.data.chats.remote.toDataMessage
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ChatsDataRepositoryImpl @Inject constructor(
    private val chatsApi: ChatsApi,
) : ChatsDataRepository {

    private val currentUserIdMutex = Mutex()
    private var cachedCurrentUserId: String? = null

    override suspend fun getChats(): List<DataChat> = wrapErrors("Failed to load chats") {
        val currentUserId = currentUserId()
        // Synapse answers an initial /sync (one without a `since` token) from a
        // cache, so it can still list rooms that were left and its timelines can
        // lag a message behind. Membership therefore comes from /joined_rooms,
        // and titles and last messages are read per room; /sync is kept only for
        // the unread counters it reports.
        val joinedRoomIds = chatsApi.joinedRooms().joinedRooms
        val syncedRooms = runCatching { chatsApi.sync().rooms?.join.orEmpty() }
            .getOrDefault(emptyMap())

        coroutineScope {
            joinedRoomIds
                .map { roomId ->
                    async {
                        val unreadCount = syncedRooms[roomId]
                            ?.unreadNotifications?.notificationCount ?: 0
                        DataChat(
                            roomId = roomId,
                            title = resolveTitle(roomId, currentUserId),
                            lastMessage = null,
                            unreadCount = unreadCount,
                            lastActivityAt = 0L,
                        ).withLatestMessage()
                    }
                }
                .awaitAll()
        }.sortedByDescending { it.lastActivityAt }
    }

    private suspend fun resolveTitle(roomId: String, currentUserId: String): String {
        return runCatching {
            chatsApi.getMembers(roomId).chunk.resolveDirectChatTitle(currentUserId)
        }.getOrNull() ?: roomId
    }

    private suspend fun DataChat.withLatestMessage(): DataChat {
        // `dir=b` walks backwards, so the first message event is the newest one.
        // A room whose history cannot be read keeps whatever /sync reported.
        val latest = runCatching {
            chatsApi.getMessages(roomId, limit = LATEST_MESSAGE_LOOKUP)
                .chunk
                .firstOrNull { it.type == MESSAGE_EVENT_TYPE }
        }.getOrNull() ?: return this
        return copy(
            lastMessage = latest.content?.body ?: lastMessage,
            lastActivityAt = maxOf(lastActivityAt, latest.originServerTs),
        )
    }

    override suspend fun getMessages(roomId: String): List<DataMessage> =
        wrapErrors("Failed to load messages") {
            val currentUserId = currentUserId()
            // `dir=b` walks backwards from the latest event, so reverse for display.
            chatsApi.getMessages(roomId).chunk
                .mapNotNull { it.toDataMessage(currentUserId) }
                .reversed()
        }

    override suspend fun sendMessage(roomId: String, body: String) =
        wrapErrors("Failed to send the message") {
            chatsApi.sendMessage(
                roomId = roomId,
                txnId = UUID.randomUUID().toString(),
                body = SendMessageRequestDto(body = body),
            )
            Unit
        }

    override suspend fun startDirectChat(matrixUserId: String): String =
        wrapErrors("Failed to start the chat") {
            val currentUserId = currentUserId()
            // Reuse a room that already holds exactly this person, so tapping
            // "Start chat" twice does not pile up duplicate rooms. Only rooms
            // reported by /joined_rooms qualify: a stale /sync would otherwise
            // hand back a room that was left, and opening it fails with 403.
            val existingRoomId = coroutineScope {
                chatsApi.joinedRooms().joinedRooms
                    .map { roomId -> async { roomId to membersOf(roomId) } }
                    .awaitAll()
                    .firstOrNull { (_, members) ->
                        members == setOf(currentUserId, matrixUserId)
                    }
                    ?.first
            }
            existingRoomId
                ?: chatsApi.createRoom(CreateRoomRequestDto(invite = listOf(matrixUserId))).roomId
        }

    private suspend fun membersOf(roomId: String): Set<String> {
        return runCatching {
            chatsApi.getMembers(roomId).chunk.memberIdsFromEvents()
        }.getOrDefault(emptySet())
    }

    override suspend fun deleteChat(roomId: String) = wrapErrors("Failed to delete the chat") {
        chatsApi.leaveRoom(roomId)
        chatsApi.forgetRoom(roomId)
    }

    private companion object {
        /** How far back to look for the newest message of a chat. */
        const val LATEST_MESSAGE_LOOKUP = 20
    }

    private suspend fun currentUserId(): String = currentUserIdMutex.withLock {
        cachedCurrentUserId ?: chatsApi.whoAmI().userId.also { cachedCurrentUserId = it }
    }

    private inline fun <T> wrapErrors(message: String, block: () -> T): T {
        return try {
            block()
        } catch (e: ChatsUnavailableDataException) {
            throw e
        } catch (e: Exception) {
            throw ChatsUnavailableDataException(message, e)
        }
    }

}
