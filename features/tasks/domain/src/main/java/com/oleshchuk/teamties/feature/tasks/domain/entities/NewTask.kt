package com.oleshchuk.teamties.feature.tasks.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id
import java.time.LocalDate

data class NewTask(
    val summary: String,
    val description: String? = null,
    val priority: TaskPriority? = null,
    val dueDate: LocalDate? = null,
    val chatId: Id? = null,
    val status: TaskStatus? = null,
    val assignToMe: Boolean = true,
)
