package com.oleshchuk.teamties.feature.tasks.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id

/**
 * Represents a Jira task (issue) assigned to the current user.
 */
interface Task {

    /**
     * Internal task identifier (Jira issue id).
     */
    val id: Id

    /**
     * Human-readable issue key, e.g. `PROJ-1`.
     */
    val key: String

    /**
     * Issue summary / title.
     */
    val title: String

    /**
     * Current workflow status.
     */
    val status: TaskStatus

    /**
     * Display name of the assignee (or `null` if unassigned).
     */
    val assignee: String?

    /**
     * Web link to the issue in Jira.
     */
    val url: String

    /**
     * Last update timestamp as returned by the source (ISO-8601 string).
     */
    val updatedAt: String

    data class Default(
        override val id: Id,
        override val key: String,
        override val title: String,
        override val status: TaskStatus,
        override val assignee: String? = null,
        override val url: String = "",
        override val updatedAt: String = "",
    ) : Task
}
