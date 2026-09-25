package com.oleshchuk.teamties.data.tasks.remote

import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.data.tasks.entities.DataTaskComment
import com.oleshchuk.teamties.data.tasks.entities.DataTaskDetails
import com.oleshchuk.teamties.data.tasks.entities.DataTaskTransition
import com.oleshchuk.teamties.data.tasks.remote.dto.TaskCommentDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TaskDetailsResponseDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TaskResponseDto
import com.oleshchuk.teamties.data.tasks.remote.dto.TaskTransitionDto

internal fun TaskResponseDto.toDataTask(): DataTask = DataTask(
    id = id,
    key = key,
    title = title,
    status = status,
    assignee = assignee,
    url = url,
    updatedAt = updatedAt,
    priority = priority,
    dueDate = dueDate,
    warnings = warnings,
)

internal fun TaskDetailsResponseDto.toDataTaskDetails(): DataTaskDetails = DataTaskDetails(
    task = task.toDataTask(),
    description = description,
    reporter = reporter,
    createdAt = createdAt,
    roomId = roomId,
    transitions = transitions.map { it.toDataTaskTransition() },
    comments = comments.map { it.toDataTaskComment() },
)

internal fun TaskTransitionDto.toDataTaskTransition(): DataTaskTransition = DataTaskTransition(
    id = id,
    name = name,
    toStatus = toStatus,
)

internal fun TaskCommentDto.toDataTaskComment(): DataTaskComment = DataTaskComment(
    id = id,
    author = author,
    body = body,
    createdAt = createdAt,
)
