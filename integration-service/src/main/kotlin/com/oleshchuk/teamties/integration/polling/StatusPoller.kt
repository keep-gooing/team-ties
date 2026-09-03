package com.oleshchuk.teamties.integration.polling

import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.links.TaskRoomRepository
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import com.oleshchuk.teamties.integration.notifications.formatStatusUpdate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import kotlin.time.Duration.Companion.seconds

/**
 * Periodically polls Jira for status changes of tracked tasks and publishes a
 * notification to the linked Matrix room via the bot when a status changes.
 *
 * Polling (rather than webhooks) is used deliberately — see README. The job
 * runs on the application's coroutine scope and stops when the app stops.
 */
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

    /** Runs a single polling cycle. Exposed for testing. */
    suspend fun pollOnce() {
        for (link in repository.all()) {
            val task = runCatching { jiraClient.getIssue(link.taskKey) }
                .onFailure { log.warn("Failed to fetch {}: {}", link.taskKey, it.message) }
                .getOrNull()
            if (task != null && task.status != link.lastStatus) {
                log.info("Status change for {}: {} -> {}", link.taskKey, link.lastStatus, task.status)
                runCatching {
                    botClient.sendMessage(
                        roomId = link.roomId,
                        text = formatStatusUpdate(task.key, task.status, task.url),
                    )
                    repository.updateStatus(link.taskKey, task.status)
                }.onFailure { log.warn("Failed to notify room {}: {}", link.roomId, it.message) }
            }
        }
    }
}
