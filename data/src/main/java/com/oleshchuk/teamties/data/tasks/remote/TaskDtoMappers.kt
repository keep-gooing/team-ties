package com.oleshchuk.teamties.data.tasks.remote

import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.data.tasks.remote.dto.TaskResponseDto

/** Maps a wire [TaskResponseDto] into the data-layer [DataTask]. */
internal fun TaskResponseDto.toDataTask(): DataTask = DataTask(
    id = id,
    key = key,
    title = title,
    status = status,
    assignee = assignee,
    url = url,
    updatedAt = updatedAt,
)
