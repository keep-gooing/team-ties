package com.oleshchuk.teamties.integration.jira

import com.oleshchuk.teamties.integration.model.Task
import com.oleshchuk.teamties.integration.model.TaskComment
import com.oleshchuk.teamties.integration.model.TaskDetails
import com.oleshchuk.teamties.integration.model.TaskTransition
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

fun JiraIssueDto.toTask(jiraBaseUrl: String): Task = Task(
    id = id,
    key = key,
    title = fields.summary?.takeIf { it.isNotBlank() } ?: "(no summary)",
    status = fields.status?.name ?: "Unknown",
    assignee = fields.assignee?.displayName ?: fields.assignee?.emailAddress,
    url = "${jiraBaseUrl.trimEnd('/')}/browse/$key",
    updatedAt = fields.updated ?: "",
    priority = fields.priority?.name?.takeIf { it.isNotBlank() },
    dueDate = fields.duedate?.takeIf { it.isNotBlank() },
)

fun JiraSearchResponse.toTasks(jiraBaseUrl: String): List<Task> =
    issues.map { it.toTask(jiraBaseUrl) }

fun JiraIssueDto.toTaskDetails(
    jiraBaseUrl: String,
    transitions: List<JiraTransitionDto>,
    comments: List<JiraCommentDto>,
    roomId: String?,
): TaskDetails = TaskDetails(
    task = toTask(jiraBaseUrl),
    description = adfToPlainText(fields.description)?.takeIf { it.isNotBlank() },
    reporter = fields.reporter?.displayName ?: fields.reporter?.emailAddress,
    createdAt = fields.created ?: "",
    roomId = roomId,
    transitions = transitions.map { it.toTaskTransition() },
    comments = comments.map { it.toTaskComment() },
)

fun JiraTransitionDto.toTaskTransition(): TaskTransition = TaskTransition(
    id = id,
    name = name ?: to?.name ?: id,
    toStatus = to?.name ?: name ?: id,
)

fun JiraCommentDto.toTaskComment(): TaskComment = TaskComment(
    id = id,
    author = author?.displayName ?: author?.emailAddress ?: "Unknown",
    body = adfToPlainText(body).orEmpty(),
    createdAt = created ?: "",
)

fun adfToPlainText(node: JsonElement?): String? {
    if (node == null) return null
    if (node is JsonPrimitive) return node.contentOrNull
    val builder = StringBuilder()
    appendAdf(node, builder)
    return builder.toString().trim()
}

private fun appendAdf(node: JsonElement, out: StringBuilder) {
    when (node) {
        is JsonArray -> node.forEach { appendAdf(it, out) }
        is JsonObject -> {
            val type = (node["type"] as? JsonPrimitive)?.contentOrNull
            when (type) {
                "text" -> out.append((node["text"] as? JsonPrimitive)?.contentOrNull.orEmpty())
                "hardBreak" -> out.append('\n')
                "mention" -> out.append(
                    ((node["attrs"] as? JsonObject)?.get("text") as? JsonPrimitive)?.contentOrNull.orEmpty()
                )
                else -> {
                    node["content"]?.let { appendAdf(it, out) }
                    if (type in BlockTypes && out.isNotEmpty() && out.last() != '\n') out.append('\n')
                }
            }
        }
        else -> Unit
    }
}

private val BlockTypes = setOf("paragraph", "heading", "listItem", "codeBlock", "blockquote", "rule")
