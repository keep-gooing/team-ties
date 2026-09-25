package com.oleshchuk.teamties.feature.tasks.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id
import java.time.LocalDate

interface Task {

    val id: Id

    val key: String

    val title: String

    val status: TaskStatus

    val assignee: String?

    val url: String

    val updatedAt: String

    val priority: TaskPriority? get() = null

    val dueDate: LocalDate? get() = null

    fun isOverdue(today: LocalDate): Boolean {
        val due = dueDate ?: return false
        return status.category != TaskStatus.Category.DONE && due.isBefore(today)
    }

    data class Default(
        override val id: Id,
        override val key: String,
        override val title: String,
        override val status: TaskStatus,
        override val assignee: String? = null,
        override val url: String = "",
        override val updatedAt: String = "",
        override val priority: TaskPriority? = null,
        override val dueDate: LocalDate? = null,
    ) : Task
}
