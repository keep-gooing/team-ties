package com.oleshchuk.teamties.glue.tasks

import com.oleshchuk.teamties.core.data.network.NetworkConfig
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.ChatsDataRepository
import com.oleshchuk.teamties.data.TasksDataRepository
import com.oleshchuk.teamties.data.chats.entities.DataAttachment
import com.oleshchuk.teamties.data.chats.entities.DataChat
import com.oleshchuk.teamties.data.chats.entities.DataMessage
import com.oleshchuk.teamties.data.tasks.entities.DataNewTask
import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.data.tasks.entities.DataTaskComment
import com.oleshchuk.teamties.data.tasks.entities.DataTaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TasksRepositoryImplTest {

    private val networkConfig = NetworkConfig(baseUrl = "http://localhost", integrationBaseUrl = "http://localhost", isDebug = true)
    private val chats = FailingInviteChatsDataRepository()
    private val newTask = NewTask(summary = "Fix login", chatId = Id("!bob"))

    @Test
    fun `failed bot invite does not add chat sync warning`() = runBlocking {
        val repository = TasksRepositoryImpl(FakeTasksDataRepository(dataTask()), chats, networkConfig)

        val creation = repository.createTask(newTask)

        assertEquals(listOf("!bob" to "@collabbot:localhost"), chats.invites)
        assertEquals("PROJ-1", creation.task.key)
        assertTrue(creation.warnings.isEmpty())
    }

    @Test
    fun `chat sync warning comes from the server`() = runBlocking {
        val created = dataTask(warnings = listOf("chat_sync_unavailable"))
        val repository = TasksRepositoryImpl(FakeTasksDataRepository(created), chats, networkConfig)

        val creation = repository.createTask(newTask)

        assertEquals(setOf(TaskCreation.Warning.CHAT_SYNC_UNAVAILABLE), creation.warnings)
    }

    private fun dataTask(warnings: List<String> = emptyList()) = DataTask(
        id = "1",
        key = "PROJ-1",
        title = "Fix login",
        status = "To Do",
        assignee = null,
        url = "url",
        updatedAt = "2026-12-05T10:00:00Z",
        warnings = warnings,
    )

    private class FakeTasksDataRepository(private val created: DataTask) : TasksDataRepository {
        override suspend fun createTask(newTask: DataNewTask): DataTask = created
        override suspend fun getMyTasks(): List<DataTask> = throw UnsupportedOperationException()
        override suspend fun getTaskDetails(taskKey: String): DataTaskDetails = throw UnsupportedOperationException()
        override suspend fun addComment(taskKey: String, body: String): DataTaskComment = throw UnsupportedOperationException()
        override suspend fun transitionTask(taskKey: String, targetStatus: String): DataTask = throw UnsupportedOperationException()
    }

    private class FailingInviteChatsDataRepository : ChatsDataRepository {
        val invites = mutableListOf<Pair<String, String>>()

        override suspend fun inviteUser(roomId: String, userId: String) {
            invites += roomId to userId
            throw IllegalStateException("@collabbot:localhost is already in the room")
        }

        override suspend fun getChats(): List<DataChat> = throw UnsupportedOperationException()
        override suspend fun getMessages(roomId: String): List<DataMessage> = throw UnsupportedOperationException()
        override suspend fun sendMessage(roomId: String, body: String, clientId: String) = throw UnsupportedOperationException()
        override suspend fun sendAttachment(roomId: String, contentUri: String, clientId: String) = throw UnsupportedOperationException()
        override suspend fun downloadAttachment(attachment: DataAttachment): String = throw UnsupportedOperationException()
        override suspend fun startDirectChat(matrixUserId: String): String = throw UnsupportedOperationException()
        override suspend fun deleteChat(roomId: String) = throw UnsupportedOperationException()
    }

}
