package com.oleshchuk.teamties.integration.polling

import com.oleshchuk.teamties.integration.jira.ChangelogUnavailableException
import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.jira.JiraException
import com.oleshchuk.teamties.integration.jira.StatusChange
import com.oleshchuk.teamties.integration.links.TaskRoomRepository
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import com.oleshchuk.teamties.integration.matrix.MatrixException
import com.oleshchuk.teamties.integration.model.Task
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import kotlin.io.path.deleteIfExists
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StatusPollerTest {

    private val file = Files.createTempFile("links", ".json")
    private val jira = mockk<JiraClient> {
        every { browseUrl(any()) } answers { "https://acme.atlassian.net/browse/${firstArg<String>()}" }
    }
    private val bot = mockk<MatrixBotClient>(relaxed = true)

    @AfterTest
    fun cleanup() = file.deleteIfExists().let {}

    private fun task(status: String) = Task(
        id = "1", key = "PROJ-1", title = "T", status = status,
        assignee = null, url = "https://acme.atlassian.net/browse/PROJ-1", updatedAt = "",
    )

    private fun change(id: Long, from: String, to: String) =
        StatusChange(id, "2026-12-05T10:00:00.000+0000", from, to)

    private fun poller(repo: TaskRoomRepository) = StatusPoller(jira, bot, repo, intervalSeconds = 60)

    private fun sentMessages(): MutableList<String> {
        val messages = mutableListOf<String>()
        val text = slot<String>()
        coEvery { bot.sendMessage(any(), capture(text)) } answers { messages += text.captured; "\$evt" }
        return messages
    }

    @Test
    fun `two transitions within one interval are posted in chronological order`() = runBlocking<Unit> {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "Backlog")
        coEvery { jira.getStatusChangelog("PROJ-1") } returns emptyList()
        poller(repo).pollOnce()

        coEvery { jira.getStatusChangelog("PROJ-1") } returns listOf(
            change(10010, "Backlog", "In Progress"),
            change(10011, "In Progress", "Done"),
        )
        coEvery { bot.canJoin("!room:localhost") } returns true
        val messages = sentMessages()

        poller(repo).pollOnce()

        assertEquals(
            listOf(
                "🔔 PROJ-1: Backlog → In Progress\n" +
                    "🔔 PROJ-1: In Progress → Done\n" +
                    "https://acme.atlassian.net/browse/PROJ-1"
            ),
            messages,
        )
        coVerify(exactly = 1) { bot.joinRoom("!room:localhost") }
        assertEquals("Done", repo.find("PROJ-1")?.lastStatus)
        assertEquals(10011L, repo.find("PROJ-1")?.lastChangelogId)
    }

    @Test
    fun `nothing is sent when the changelog has no new entries`() = runBlocking<Unit> {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "In Progress")
        repo.updateProgress("PROJ-1", "In Progress", 10010)
        coEvery { jira.getStatusChangelog("PROJ-1") } returns listOf(change(10010, "To Do", "In Progress"))

        poller(repo).pollOnce()

        coVerify(exactly = 0) { bot.sendMessage(any(), any()) }
        assertEquals(10010L, repo.find("PROJ-1")?.lastChangelogId)
    }

    @Test
    fun `restart with the same changelog produces no duplicates`() = runBlocking<Unit> {
        TaskRoomRepository(file).apply {
            link("PROJ-1", "!room:localhost", "To Do")
            updateProgress("PROJ-1", "To Do", 0)
        }
        coEvery { jira.getStatusChangelog("PROJ-1") } returns listOf(change(10020, "To Do", "In Progress"))
        val messages = sentMessages()

        poller(TaskRoomRepository(file)).pollOnce()
        poller(TaskRoomRepository(file)).pollOnce()

        assertEquals(1, messages.size)
        assertEquals("🔔 PROJ-1: To Do → In Progress\nhttps://acme.atlassian.net/browse/PROJ-1", messages.single())
    }

    @Test
    fun `only transitions after the stored marker are posted`() = runBlocking<Unit> {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "In Progress")
        repo.updateProgress("PROJ-1", "In Progress", 10010)
        coEvery { jira.getStatusChangelog("PROJ-1") } returns listOf(
            change(10010, "To Do", "In Progress"),
            change(10015, "In Progress", "Review"),
        )
        val messages = sentMessages()

        poller(repo).pollOnce()

        assertEquals("🔔 PROJ-1: In Progress → Review\nhttps://acme.atlassian.net/browse/PROJ-1", messages.single())
    }

    @Test
    fun `legacy record whose status matches the history is baselined without messages`() = runBlocking<Unit> {
        file.writeText("""[{"taskKey":"PROJ-1","roomId":"!room:localhost","lastStatus":"Done"}]""")
        val repo = TaskRoomRepository(file)
        coEvery { jira.getStatusChangelog("PROJ-1") } returns listOf(
            change(1, "Backlog", "To Do"),
            change(2, "To Do", "In Progress"),
            change(3, "In Progress", "Done"),
        )

        poller(repo).pollOnce()

        coVerify(exactly = 0) { bot.sendMessage(any(), any()) }
        assertEquals(3L, repo.find("PROJ-1")?.lastChangelogId)
        assertEquals("Done", repo.find("PROJ-1")?.lastStatus)
    }

    @Test
    fun `legacy record posts only transitions after its last known status`() = runBlocking<Unit> {
        file.writeText("""[{"taskKey":"PROJ-1","roomId":"!room:localhost","lastStatus":"Backlog"}]""")
        val repo = TaskRoomRepository(file)
        coEvery { jira.getStatusChangelog("PROJ-1") } returns listOf(
            change(1, "To Do", "Backlog"),
            change(2, "Backlog", "In Progress"),
            change(3, "In Progress", "Done"),
        )
        val messages = sentMessages()

        poller(repo).pollOnce()

        assertEquals(
            "🔔 PROJ-1: Backlog → In Progress\n🔔 PROJ-1: In Progress → Done\nhttps://acme.atlassian.net/browse/PROJ-1",
            messages.single(),
        )
        assertEquals(3L, repo.find("PROJ-1")?.lastChangelogId)
    }

    @Test
    fun `falls back to comparing the current status when the changelog is forbidden`() = runBlocking<Unit> {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "To Do")
        repo.updateProgress("PROJ-1", "To Do", 10010)
        coEvery { jira.getStatusChangelog("PROJ-1") } throws ChangelogUnavailableException("PROJ-1", "403 Forbidden")
        coEvery { jira.getIssue("PROJ-1") } returns task("In Progress")
        val messages = sentMessages()

        poller(repo).pollOnce()

        assertEquals("🔔 PROJ-1: To Do → In Progress\nhttps://acme.atlassian.net/browse/PROJ-1", messages.single())
        assertEquals("In Progress", repo.find("PROJ-1")?.lastStatus)
        assertNull(repo.find("PROJ-1")?.lastChangelogId)
    }

    @Test
    fun `no duplicate after the changelog recovers from a fallback notification`() = runBlocking<Unit> {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "To Do")
        repo.updateProgress("PROJ-1", "To Do", 10010)
        coEvery { jira.getStatusChangelog("PROJ-1") } throws JiraException("timeout")
        coEvery { jira.getIssue("PROJ-1") } returns task("In Progress")
        val messages = sentMessages()
        poller(repo).pollOnce()

        coEvery { jira.getStatusChangelog("PROJ-1") } returns listOf(
            change(10010, "Backlog", "To Do"),
            change(10020, "To Do", "In Progress"),
        )
        poller(repo).pollOnce()

        assertEquals(1, messages.size)
        assertEquals(10020L, repo.find("PROJ-1")?.lastChangelogId)
    }

    @Test
    fun `fallback does not notify when the current status is unchanged`() = runBlocking<Unit> {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "Done")
        coEvery { jira.getStatusChangelog("PROJ-1") } throws JiraException("boom")
        coEvery { jira.getIssue("PROJ-1") } returns task("Done")

        poller(repo).pollOnce()

        coVerify(exactly = 0) { bot.sendMessage(any(), any()) }
    }

    @Test
    fun `marker is kept when the room cannot be notified so the change is retried`() = runBlocking<Unit> {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!lobby:localhost", "To Do")
        repo.updateProgress("PROJ-1", "To Do", 0)
        coEvery { jira.getStatusChangelog("PROJ-1") } returns listOf(change(5, "To Do", "In Progress"))
        coEvery { bot.canJoin("!lobby:localhost") } returns false
        coEvery { bot.sendMessage("!lobby:localhost", any()) } throws MatrixException("Send message failed: 403 Forbidden")

        poller(repo).pollOnce()

        coVerify(exactly = 0) { bot.joinRoom(any()) }
        assertEquals("To Do", repo.find("PROJ-1")?.lastStatus)
        assertEquals(0L, repo.find("PROJ-1")?.lastChangelogId)
    }
}
