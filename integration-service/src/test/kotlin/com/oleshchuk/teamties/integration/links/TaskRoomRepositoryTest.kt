package com.oleshchuk.teamties.integration.links

import java.nio.file.Files
import kotlin.io.path.deleteIfExists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TaskRoomRepositoryTest {

    private val file = Files.createTempFile("links", ".json")

    @AfterTest
    fun cleanup() {
        file.deleteIfExists()
    }

    @Test
    fun `link is persisted and reloaded from disk`() {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "To Do")

        val reloaded = TaskRoomRepository(file)
        val link = reloaded.find("PROJ-1")

        assertEquals("!room:localhost", link?.roomId)
        assertEquals("To Do", link?.lastStatus)
    }

    @Test
    fun `updateStatus changes only the status`() {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "To Do")

        repo.updateStatus("PROJ-1", "In Progress")

        val link = repo.find("PROJ-1")
        assertEquals("!room:localhost", link?.roomId)
        assertEquals("In Progress", link?.lastStatus)
    }

    @Test
    fun `updateStatus is a no-op for unknown task`() {
        val repo = TaskRoomRepository(file)
        repo.updateStatus("NOPE-1", "Done")
        assertNull(repo.find("NOPE-1"))
    }

    @Test
    fun `all returns every link`() {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!a", "To Do")
        repo.link("PROJ-2", "!b", "Done")
        assertEquals(setOf("PROJ-1", "PROJ-2"), repo.all().map { it.taskKey }.toSet())
    }

    @Test
    fun `legacy file without changelog marker is read with a null marker`() {
        file.writeText("""[{"taskKey":"PROJ-1","roomId":"!room:localhost","lastStatus":"To Do"}]""")

        val link = TaskRoomRepository(file).find("PROJ-1")

        assertEquals("To Do", link?.lastStatus)
        assertNull(link?.lastChangelogId)
    }

    @Test
    fun `updateProgress persists status and changelog marker`() {
        val repo = TaskRoomRepository(file)
        repo.link("PROJ-1", "!room:localhost", "To Do")

        repo.updateProgress("PROJ-1", "Done", 10011)

        val reloaded = TaskRoomRepository(file).find("PROJ-1")
        assertEquals("Done", reloaded?.lastStatus)
        assertEquals(10011L, reloaded?.lastChangelogId)
        assertTrue("\"lastChangelogId\": 10011" in file.readText())
    }
}
