package com.oleshchuk.teamties.integration.search

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import org.slf4j.LoggerFactory

/**
 * Cross-cutting search: aggregates Jira issues and Matrix messages. Each source
 * is queried independently — a failure or missing configuration in one source
 * yields an empty contribution rather than failing the whole request.
 */
class SearchService(
    private val jiraClient: JiraClient,
    private val botClient: MatrixBotClient,
    private val config: AppConfig,
) {
    private val log = LoggerFactory.getLogger(SearchService::class.java)

    suspend fun search(query: String): SearchResponse {
        val tasks = if (config.jira.isConfigured) {
            runCatching { jiraClient.searchTasks(query) }
                .onFailure { log.warn("Jira search failed: {}", it.message) }
                .getOrDefault(emptyList())
        } else emptyList()

        val messages = if (config.matrix.isConfigured) {
            runCatching { botClient.searchMessages(query) }
                .onFailure { log.warn("Matrix search failed: {}", it.message) }
                .getOrDefault(emptyList())
        } else emptyList()

        return aggregateSearch(query, tasks, messages)
    }
}
