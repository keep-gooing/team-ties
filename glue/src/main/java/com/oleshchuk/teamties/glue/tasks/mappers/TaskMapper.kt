package com.oleshchuk.teamties.glue.tasks.mappers

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus

/** Maps a data-layer [DataTask] into the domain [Task]. */
fun DataTask.toDomainTask(): Task = Task.Default(
    id = Id(id),
    key = key,
    title = title,
    status = TaskStatus(status),
    assignee = assignee,
    url = url,
    updatedAt = updatedAt,
)
