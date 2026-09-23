package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.chats.entities.DataChat
import com.oleshchuk.teamties.data.chats.entities.DataMessage

/**
 * Chats backed by the Matrix homeserver.
 *
 * Every method throws
 * [com.oleshchuk.teamties.data.chats.exceptions.ChatsUnavailableDataException]
 * when the homeserver is unreachable or rejects the request.
 */
interface ChatsDataRepository {

    /** Joined rooms, most recently active first. */
    suspend fun getChats(): List<DataChat>

    /** Message history of [roomId], oldest first. */
    suspend fun getMessages(roomId: String): List<DataMessage>

    suspend fun sendMessage(roomId: String, body: String)

    /**
     * Returns an existing direct chat with [matrixUserId] or creates one,
     * and answers with its room id.
     */
    suspend fun startDirectChat(matrixUserId: String): String

    /** Leaves and forgets [roomId] so it disappears from the chat list. */
    suspend fun deleteChat(roomId: String)

}
