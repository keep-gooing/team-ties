package com.oleshchuk.teamties.feature.search.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

/**
 * A unified cross-cutting search result. Subtypes carry the data needed to
 * navigate to the underlying task or message.
 */
sealed interface SearchResult {
    val id: Id
    val title: String
    val subtitle: String

    /** A Jira task match. */
    data class TaskResult(
        override val id: Id,
        override val title: String,
        override val subtitle: String,
        val taskKey: String,
        val url: String,
    ) : SearchResult

    /** A Matrix message match. */
    data class MessageResult(
        override val id: Id,
        override val title: String,
        override val subtitle: String,
        val roomId: String,
        val eventId: String,
    ) : SearchResult
}
