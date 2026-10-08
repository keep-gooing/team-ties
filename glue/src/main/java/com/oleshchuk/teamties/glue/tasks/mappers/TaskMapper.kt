package com.oleshchuk.teamties.glue.tasks.mappers

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.tasks.entities.DataNewTask
import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.data.tasks.entities.DataTaskComment
import com.oleshchuk.teamties.data.tasks.entities.DataTaskDetails
import com.oleshchuk.teamties.data.tasks.entities.DataTaskTransition
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskTransition
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

fun DataTask.toDomainTask(): Task = Task.Default(
    id = Id(id),
    key = key,
    title = title,
    status = TaskStatus(status),
    assignee = assignee,
    url = url,
    updatedAt = updatedAt,
    priority = TaskPriority.fromName(priority),
    dueDate = dueDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
)

fun DataTaskDetails.toDomainTaskDetails(): TaskDetails = TaskDetails(
    task = task.toDomainTask(),
    description = description,
    reporter = reporter,
    createdAtMillis = parseJiraTimestamp(createdAt),
    chatId = roomId?.let(::Id),
    transitions = transitions.map { it.toDomainTransition() },
    comments = comments.map { it.toDomainComment() },
)

fun DataTaskTransition.toDomainTransition(): TaskTransition = TaskTransition(
    id = id,
    name = name,
    targetStatus = TaskStatus(toStatus),
)

fun DataTaskComment.toDomainComment(): TaskComment = TaskComment(
    id = id,
    author = author,
    body = body,
    createdAtMillis = parseJiraTimestamp(createdAt),
)

fun NewTask.toDataNewTask(): DataNewTask = DataNewTask(
    summary = summary,
    description = description,
    priority = priority?.jiraName,
    dueDate = dueDate?.toString(),
    roomId = chatId?.value,
    status = status?.name,
    assignToMe = assignToMe,
)

fun parseJiraTimestamp(value: String): Long {
    if (value.isBlank()) return 0L
    return runCatching { OffsetDateTime.parse(value, JiraTimestampFormat) }
        .recoverCatching { OffsetDateTime.parse(value) }
        .map { it.toInstant().toEpochMilli() }
        .getOrDefault(0L)
}

private val JiraTimestampFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ")
