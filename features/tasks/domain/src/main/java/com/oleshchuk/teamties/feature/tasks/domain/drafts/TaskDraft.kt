package com.oleshchuk.teamties.feature.tasks.domain.drafts

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import java.time.LocalDate

data class TaskDraft(
    val summary: String,
    val description: String? = null,
    val priority: TaskPriority? = null,
    val dueDate: LocalDate? = null,
) {

    fun toNewTask(chatId: Id? = null) = NewTask(
        summary = summary,
        description = description,
        priority = priority,
        dueDate = dueDate,
        chatId = chatId,
    )

}
