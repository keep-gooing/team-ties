package com.oleshchuk.teamties.data.chats

import com.oleshchuk.teamties.core.data.network.NetworkConfig
import com.oleshchuk.teamties.core.essentials.coroutines.rethrowWrapped
import com.oleshchuk.teamties.core.essentials.coroutines.runCatchingCancellable
import com.oleshchuk.teamties.data.ChatsDataRepository
import com.oleshchuk.teamties.data.chats.entities.DataAttachment
import com.oleshchuk.teamties.data.chats.entities.DataChat
import com.oleshchuk.teamties.data.chats.entities.DataMessage
import com.oleshchuk.teamties.data.chats.exceptions.ChatsUnavailableDataException
import com.oleshchuk.teamties.data.chats.media.LocalMediaReader
import com.oleshchuk.teamties.data.chats.remote.ChatsApi
import com.oleshchuk.teamties.data.chats.remote.FILE_MESSAGE_TYPE
import com.oleshchuk.teamties.data.chats.remote.IMAGE_MESSAGE_TYPE
import com.oleshchuk.teamties.data.chats.remote.MESSAGE_EVENT_TYPE
import com.oleshchuk.teamties.data.chats.remote.dto.CreateRoomRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.MediaInfoDto
import com.oleshchuk.teamties.data.chats.remote.dto.RoomEventDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMediaMessageRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMessageRequestDto
import com.oleshchuk.teamties.data.chats.remote.directChatRank
import com.oleshchuk.teamties.data.chats.remote.resolveChatTitle
import com.oleshchuk.teamties.data.chats.remote.dto.InviteRequestDto
import com.oleshchuk.teamties.data.chats.remote.toDataMessage
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ChatsDataRepositoryImpl @Inject constructor(
    private val chatsApi: ChatsApi,
    private val networkConfig: NetworkConfig,
    private val mediaReader: LocalMediaReader,
) : ChatsDataRepository {

    private val currentUserIdMutex = Mutex()
    private var cachedCurrentUserId: String? = null

    override suspend fun getChats(): List<DataChat> = wrapErrors("Failed to load chats") {
        val currentUserId = currentUserId()
        val joinedRoomIds = chatsApi.joinedRooms().joinedRooms
        val syncedRooms = runCatchingCancellable { chatsApi.sync().rooms?.join.orEmpty() }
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
        val state = runCatchingCancellable { chatsApi.getState(roomId) }.getOrNull()
            ?: return roomId
        return state.resolveChatTitle(currentUserId, ignoredUserIds = setOf(networkConfig.botUserId)) ?: EMPTY_ROOM_TITLE
    }

    private suspend fun DataChat.withLatestMessage(): DataChat {
        val latest = runCatchingCancellable {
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
            chatsApi.getMessages(roomId).chunk
                .mapNotNull { it.toDataMessage(currentUserId) }
                .reversed()
        }

    override suspend fun sendMessage(roomId: String, body: String, clientId: String) =
        wrapErrors("Failed to send the message") {
            chatsApi.sendMessage(
                roomId = roomId,
                txnId = clientId,
                body = SendMessageRequestDto(body = body),
            )
            Unit
        }

    override suspend fun sendAttachment(roomId: String, contentUri: String, clientId: String) =
        wrapErrors("Failed to send the attachment") {
            val media = mediaReader.read(contentUri)
            val upload = chatsApi.upload(
                fileName = media.name,
                body = media.bytes.toRequestBody(media.mimeType.toMediaTypeOrNull()),
            )
            chatsApi.sendMediaMessage(
                roomId = roomId,
                txnId = clientId,
                body = SendMediaMessageRequestDto(
                    body = media.name,
                    msgtype = if (media.isImage) IMAGE_MESSAGE_TYPE else FILE_MESSAGE_TYPE,
                    url = upload.contentUri,
                    info = MediaInfoDto(
                        mimetype = media.mimeType,
                        size = media.bytes.size.toLong(),
                        w = media.width,
                        h = media.height,
                    ),
                ),
            )
            Unit
        }

    override suspend fun downloadAttachment(attachment: DataAttachment): String =
        wrapErrors("Failed to download ${attachment.name}") {
            val target = mediaReader.cachedFile(attachment.mxcUri, attachment.name)
            if (!target.exists()) {
                val (serverName, mediaId) = attachment.mxcUri
                    .removePrefix("mxc://")
                    .split('/', limit = 2)
                    .takeIf { it.size == 2 }
                    ?: throw IllegalArgumentException("Invalid media uri ${attachment.mxcUri}")
                val body = runCatchingCancellable { chatsApi.download(serverName, mediaId) }
                    .getOrElse { chatsApi.downloadLegacy(serverName, mediaId) }
                mediaReader.save(body, target)
            }
            target.absolutePath
        }

    override suspend fun startDirectChat(matrixUserId: String): String =
        wrapErrors("Failed to start the chat") {
            val currentUserId = currentUserId()
            val ignoredUserIds = setOf(networkConfig.botUserId)
            val existingRoomId = coroutineScope {
                chatsApi.joinedRooms().joinedRooms
                    .map { roomId ->
                        async {
                            membersOf(roomId).directChatRank(currentUserId, matrixUserId, ignoredUserIds)
                                ?.let { rank -> roomId to rank }
                        }
                    }
                    .awaitAll()
                    .filterNotNull()
                    .minByOrNull { (_, rank) -> rank }
                    ?.first
            }
            existingRoomId
                ?: chatsApi.createRoom(CreateRoomRequestDto(invite = listOf(matrixUserId))).roomId
        }

    private suspend fun membersOf(roomId: String): List<RoomEventDto> {
        return runCatchingCancellable {
            chatsApi.getMembers(roomId).chunk
        }.getOrDefault(emptyList())
    }

    override suspend fun inviteUser(roomId: String, userId: String) =
        wrapErrors("Failed to invite $userId") {
            chatsApi.invite(roomId, InviteRequestDto(userId = userId))
        }

    override suspend fun deleteChat(roomId: String) = wrapErrors("Failed to delete the chat") {
        chatsApi.leaveRoom(roomId)
        chatsApi.forgetRoom(roomId)
    }

    private companion object {
        const val LATEST_MESSAGE_LOOKUP = 20

        const val EMPTY_ROOM_TITLE = "Empty room"
    }

    private suspend fun currentUserId(): String = currentUserIdMutex.withLock {
        cachedCurrentUserId ?: chatsApi.whoAmI().userId.also { cachedCurrentUserId = it }
    }

    private inline fun <T> wrapErrors(message: String, block: () -> T): T {
        return rethrowWrapped({ e -> e as? ChatsUnavailableDataException ?: ChatsUnavailableDataException(message, e) }, block)
    }

}
