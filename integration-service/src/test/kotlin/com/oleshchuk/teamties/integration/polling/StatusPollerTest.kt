package com.oleshchuk.teamties.integration.polling

import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.links.TaskRoomRepository
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import com.oleshchuk.teamties.integration.matrix.MatrixException
import com.oleshchuk.teamties.integration.model.Task
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import kotlin.io.path.deleteIfExists
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class StatusPollerTest {

    private val file = Files.createTempFile("links", ".json")
    private val jira = mockk<JiraClient>()
    private val bot = mockk<MatrixBotClient>(relaxed = true)

    @AfterTest
    fun cleanup() = file.deleteIfExists().let {}

    private fun task(status: String) = Task(
        id = "1", key = "PROJ-1", title = "T", status = status,
        assignee = null, url = "https://acme.atlassian.net/browse/PROJ-1", updatedAt = "",
    )

    @Test
    fun `notifies the linked room when status changes and records new status`() = runBlocking {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "To Do")
        coEvery { jira.getIssue("PROJ-1") } returns task("In Progress")
        coEvery { bot.canJoin("!room:localhost") } returns true

        val poller = StatusPoller(jira, bot, repo, intervalSeconds = 60)
        poller.pollOnce()

        coVerify(exactly = 1) { bot.joinRoom("!room:localhost") }
        coVerify(exactly = 1) {
            bot.sendMessage(eq("!room:localhost"), match { it.contains("PROJ-1") && it.contains("In Progress") })
        }
        assertEquals("In Progress", repo.find("PROJ-1")?.lastStatus)
    }

    @Test
    fun `does not notify when status is unchanged`() = runBlocking {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "Done")
        coEvery { jira.getIssue("PROJ-1") } returns task("Done")

        StatusPoller(jira, bot, repo, 60).pollOnce()

        coVerify(exactly = 0) { bot.sendMessage(any(), any()) }
    }

    @Test
    fun `does not join or record status for a room the bot is not invited to`() = runBlocking {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!lobby:localhost", "To Do")
        coEvery { jira.getIssue("PROJ-1") } returns task("In Progress")
        coEvery { bot.canJoin("!lobby:localhost") } returns false
        coEvery { bot.sendMessage("!lobby:localhost", any()) } throws MatrixException("Send message failed: 403 Forbidden")

        StatusPoller(jira, bot, repo, 60).pollOnce()

        coVerify(exactly = 0) { bot.joinRoom(any()) }
        assertEquals("To Do", repo.find("PROJ-1")?.lastStatus)
    }
}
