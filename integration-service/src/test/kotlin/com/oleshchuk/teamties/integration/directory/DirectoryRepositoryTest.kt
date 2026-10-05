package com.oleshchuk.teamties.integration.directory

import java.nio.file.Files
import kotlin.io.path.deleteIfExists
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DirectoryRepositoryTest {

    private val file = Files.createTempFile("directory", ".json")

    @AfterTest
    fun cleanup() {
        file.deleteIfExists()
    }

    @Test
    fun `loads employees from the configured file`() {
        file.writeText(
            """
            [
              {"id":"1","name":"Alice","department":"Eng","role":"Dev","matrixUserId":"@alice:localhost"},
              {"id":"2","name":"Bob","department":"Eng","role":"Dev","email":"bob@x.io","matrixUserId":"@bob:localhost"}
            ]
            """.trimIndent()
        )
        val repo = DirectoryRepository(file.toString())

        val all = repo.getAll()
        assertEquals(2, all.size)
        assertEquals("Alice", repo.findById("1")?.name)
        assertEquals("bob@x.io", repo.findById("2")?.email)
        assertNull(repo.findById("999"))
    }

    @Test
    fun `falls back to the bundled sample when no file configured`() {
        val repo = DirectoryRepository(filePath = "")
        assertTrue(repo.getAll().isNotEmpty())
        assertEquals("@alice:localhost", repo.findById("EMP-1042")?.matrixUserId)
    }

    @Test
    fun `reads the extended profile fields of the bundled sample`() {
        val alice = DirectoryRepository(filePath = "").findById("EMP-1042")

        assertEquals("alice.anderson@corp.example.com", alice?.email)
        assertEquals("Europe/Kyiv", alice?.timeZone)
        assertEquals("Erik Eriksson", alice?.manager)
        assertTrue(alice?.skills.orEmpty().contains("Kotlin"))
    }

    @Test
    fun `keeps optional profile fields null when the source omits them`() {
        file.writeText(
            """[{"id":"1","name":"Alice","department":"Eng","role":"Dev","matrixUserId":"@alice:localhost"}]"""
        )
        val alice = DirectoryRepository(file.toString()).findById("1")

        assertNull(alice?.phone)
        assertNull(alice?.manager)
        assertEquals(emptyList(), alice?.skills)
    }
}
