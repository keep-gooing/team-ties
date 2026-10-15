package com.oleshchuk.teamties.integration.polling

import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.jira.StatusChange
import com.oleshchuk.teamties.integration.links.TaskRoomLink
import com.oleshchuk.teamties.integration.links.TaskRoomRepository
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import com.oleshchuk.teamties.integration.notifications.StatusTransition
import com.oleshchuk.teamties.integration.notifications.formatStatusTransitions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import kotlin.time.Duration.Companion.seconds

class StatusPoller(
    private val jiraClient: JiraClient,
    private val botClient: MatrixBotClient,
    private val repository: TaskRoomRepository,
    private val intervalSeconds: Long,
) {
    private val log = LoggerFactory.getLogger(StatusPoller::class.java)

    fun start(scope: CoroutineScope): Job = scope.launch {
        log.info("Status poller started (interval = {}s)", intervalSeconds)
        while (isActive) {
            delay(intervalSeconds.seconds)
            runCatching { pollOnce() }
                .onFailure { log.warn("Polling cycle failed: {}", it.message) }
        }
    }

    suspend fun pollOnce() {
        for (link in repository.all()) {
            val changes = runCatching { jiraClient.getStatusChangelog(link.taskKey) }
                .onFailure {
                    log.warn("Changelog for {} unavailable, comparing current status instead: {}", link.taskKey, it.message)
                }
                .getOrNull()
            if (changes != null) {
                pollChangelog(link, changes)
            } else {
                pollCurrentStatus(link)
            }
        }
    }

    private suspend fun pollChangelog(link: TaskRoomLink, changes: List<StatusChange>) {
        val fresh = newChanges(link, changes)
        if (fresh.isEmpty()) {
            val marker = link.lastChangelogId ?: changes.lastOrNull()?.id ?: BASELINE_EMPTY
            if (marker != link.lastChangelogId) {
                repository.updateProgress(link.taskKey, link.lastStatus, marker)
            }
            return
        }
        log.info(
            "Status changes for {}: {}",
            link.taskKey,
            fresh.joinToString { "${it.from} -> ${it.to}" },
        )
        notify(link, fresh.map { StatusTransition(it.from, it.to) }) {
            repository.updateProgress(link.taskKey, fresh.last().to, fresh.last().id)
        }
    }

    private fun newChanges(link: TaskRoomLink, changes: List<StatusChange>): List<StatusChange> {
        val marker = link.lastChangelogId
        if (marker != null) return changes.filter { it.id > marker }
        val latest = changes.lastOrNull() ?: return emptyList()
        if (latest.to == link.lastStatus) return emptyList()
        val lastSeen = changes.indexOfLast { it.to == link.lastStatus }
        return if (lastSeen >= 0) changes.subList(lastSeen + 1, changes.size) else listOf(latest)
    }

    private suspend fun pollCurrentStatus(link: TaskRoomLink) {
        val task = runCatching { jiraClient.getIssue(link.taskKey) }
            .onFailure { log.warn("Failed to fetch {}: {}", link.taskKey, it.message) }
            .getOrNull()
        if (task == null || task.status == link.lastStatus) return
        log.info("Status change for {}: {} -> {}", link.taskKey, link.lastStatus, task.status)
        notify(link, listOf(StatusTransition(link.lastStatus, task.status))) {
            repository.updateProgress(link.taskKey, task.status, lastChangelogId = null)
        }
    }

    private suspend fun notify(link: TaskRoomLink, transitions: List<StatusTransition>, onSent: () -> Unit) {
        runCatching {
            runCatching { if (botClient.canJoin(link.roomId)) botClient.joinRoom(link.roomId) }
            botClient.sendMessage(
                roomId = link.roomId,
                text = formatStatusTransitions(link.taskKey, transitions, jiraClient.browseUrl(link.taskKey)),
            )
            onSent()
        }.onFailure { log.warn("Failed to notify room {}: {}", link.roomId, it.message) }
    }

    private companion object {
        const val BASELINE_EMPTY = 0L
    }
}
