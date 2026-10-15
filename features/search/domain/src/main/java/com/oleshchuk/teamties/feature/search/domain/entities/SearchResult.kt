package com.oleshchuk.teamties.feature.search.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

sealed interface SearchResult {
    val id: Id
    val title: String
    val subtitle: String

    data class TaskResult(
        override val id: Id,
        override val title: String,
        override val subtitle: String,
        val taskKey: String,
        val url: String,
    ) : SearchResult

    data class MessageResult(
        override val id: Id,
        override val title: String,
        override val subtitle: String,
        val chatId: Id,
        val chatTitle: String,
        val messageId: Id,
    ) : SearchResult
}
