package com.oleshchuk.teamties.integration.links

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

class TaskRoomRepository(
    private val file: Path,
    private val json: Json = Json { prettyPrint = true; ignoreUnknownKeys = true },
) {
    private val log = LoggerFactory.getLogger(TaskRoomRepository::class.java)
    private val lock = Any()
    private val links = LinkedHashMap<String, TaskRoomLink>()
    private val serializer = ListSerializer(TaskRoomLink.serializer())

    init {
        load()
    }

    private fun load() = synchronized(lock) {
        if (!file.exists()) return@synchronized
        val content = file.readText()
        if (content.isBlank()) return@synchronized
        runCatching {
            json.decodeFromString(serializer, content)
                .forEach { links[it.taskKey] = it }
        }.onFailure { log.warn("Failed to read links file {}: {}", file, it.message) }
    }

    fun link(taskKey: String, roomId: String, status: String, lastChangelogId: Long? = null): Unit = synchronized(lock) {
        links[taskKey] = TaskRoomLink(taskKey, roomId, status, lastChangelogId)
        persist()
    }

    fun updateStatus(taskKey: String, status: String): Unit = synchronized(lock) {
        val existing = links[taskKey] ?: return@synchronized
        links[taskKey] = existing.copy(lastStatus = status)
        persist()
    }

    fun updateProgress(taskKey: String, status: String, lastChangelogId: Long?): Unit = synchronized(lock) {
        val existing = links[taskKey] ?: return@synchronized
        links[taskKey] = existing.copy(lastStatus = status, lastChangelogId = lastChangelogId)
        persist()
    }

    fun all(): List<TaskRoomLink> = synchronized(lock) { links.values.toList() }

    fun find(taskKey: String): TaskRoomLink? = synchronized(lock) { links[taskKey] }

    private fun persist() {
        runCatching {
            file.createParentDirectories()
            file.writeText(json.encodeToString(serializer, links.values.toList()))
        }.onFailure { log.error("Failed to persist links file {}: {}", file, it.message) }
    }
}
