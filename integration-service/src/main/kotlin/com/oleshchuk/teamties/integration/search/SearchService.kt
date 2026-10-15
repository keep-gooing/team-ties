package com.oleshchuk.teamties.integration.search

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import com.oleshchuk.teamties.integration.model.Task
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.slf4j.LoggerFactory

class SearchService(
    private val jiraClient: JiraClient,
    private val botClient: MatrixBotClient,
    private val config: AppConfig,
) {
    private val log = LoggerFactory.getLogger(SearchService::class.java)

    suspend fun search(query: String): SearchResponse = coroutineScope {
        val tasks = async {
            if (config.jira.isConfigured) {
                val byKey = async { findTaskByKey(query) }
                val found = runCatching { jiraClient.searchTasks(query) }
                    .onFailure { log.warn("Jira search failed: {}", it.message) }
                    .getOrDefault(emptyList())
                val exact = byKey.await()
                if (exact == null) found else listOf(exact) + found.filterNot { it.key == exact.key }
            } else emptyList()
        }
        val messages = async {
            if (config.matrix.isConfigured) {
                runCatching { botClient.searchMessages(query) }
                    .onFailure { log.warn("Matrix search failed: {}", it.message) }
                    .getOrDefault(emptyList())
            } else emptyList()
        }
        aggregateSearch(query, tasks.await(), messages.await())
    }

    private suspend fun findTaskByKey(query: String): Task? {
        if (!JIRA_KEY.matches(query)) return null
        return runCatching { jiraClient.getIssue(query) }
            .onFailure { log.info("No Jira task for key {}: {}", query, it.message) }
            .getOrNull()
    }

    private companion object {
        val JIRA_KEY = Regex("^[A-Z][A-Z0-9]+-\\d+$")
    }
}
