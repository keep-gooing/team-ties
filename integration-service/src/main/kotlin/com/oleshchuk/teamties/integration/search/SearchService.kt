package com.oleshchuk.teamties.integration.search

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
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
                runCatching { jiraClient.searchTasks(query) }
                    .onFailure { log.warn("Jira search failed: {}", it.message) }
                    .getOrDefault(emptyList())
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
}
