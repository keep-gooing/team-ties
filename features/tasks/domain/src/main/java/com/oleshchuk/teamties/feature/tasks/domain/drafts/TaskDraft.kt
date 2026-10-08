package com.oleshchuk.teamties.feature.tasks.domain.drafts

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import java.time.LocalDate

data class TaskDraft(
    val summary: String,
    val description: String? = null,
    val priority: TaskPriority? = null,
    val dueDate: LocalDate? = null,
    val status: TaskStatus? = null,
    val assignToMe: Boolean = true,
) {

    fun toNewTask(chatId: Id? = null) = NewTask(
        summary = summary,
        description = description,
        priority = priority,
        dueDate = dueDate,
        chatId = chatId,
        status = status,
        assignToMe = assignToMe,
    )

}
