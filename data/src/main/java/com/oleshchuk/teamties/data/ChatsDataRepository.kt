package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.chats.entities.DataAttachment
import com.oleshchuk.teamties.data.chats.entities.DataChat
import com.oleshchuk.teamties.data.chats.entities.DataMessage

interface ChatsDataRepository {

    suspend fun getChats(): List<DataChat>

    suspend fun getMessages(roomId: String): List<DataMessage>

    suspend fun sendMessage(roomId: String, body: String, clientId: String)

    suspend fun sendAttachment(roomId: String, contentUri: String, clientId: String)

    suspend fun downloadAttachment(attachment: DataAttachment): String

    suspend fun startDirectChat(matrixUserId: String): String

    suspend fun inviteUser(roomId: String, userId: String)

    suspend fun deleteChat(roomId: String)

}
