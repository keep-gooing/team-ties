package com.oleshchuk.teamties.integration.directory

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText

/**
 * Read-only employee directory, sourced from a JSON seed file.
 *
 * The seed file is configurable ([filePath]); when not provided it falls back
 * to the bundled `directory.sample.json` resource so the service works out of
 * the box. See the README for how to point this at a real HR/LDAP source.
 */
class DirectoryRepository(
    private val filePath: String = "",
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    private val log = LoggerFactory.getLogger(DirectoryRepository::class.java)
    private val serializer = ListSerializer(Employee.serializer())

    private val employees: List<Employee> by lazy { loadSeed() }

    fun getAll(): List<Employee> = employees

    fun findById(id: String): Employee? = employees.firstOrNull { it.id == id }

    private fun loadSeed(): List<Employee> {
        val text = readConfiguredFile() ?: readBundledResource()
        if (text.isNullOrBlank()) {
            log.warn("No directory seed found; returning empty directory.")
            return emptyList()
        }
        return runCatching { json.decodeFromString(serializer, text) }
            .onFailure { log.error("Failed to parse directory seed: {}", it.message) }
            .getOrDefault(emptyList())
    }

    private fun readConfiguredFile(): String? {
        if (filePath.isBlank()) return null
        val path = Path.of(filePath)
        return if (path.exists()) path.readText() else {
            log.warn("Configured DIRECTORY_FILE {} not found; using bundled sample.", filePath)
            null
        }
    }

    private fun readBundledResource(): String? =
        javaClass.getResourceAsStream("/directory.sample.json")?.bufferedReader()?.use { it.readText() }
}
