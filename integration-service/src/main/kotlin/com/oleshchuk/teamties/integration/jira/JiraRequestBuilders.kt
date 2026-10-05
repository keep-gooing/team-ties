package com.oleshchuk.teamties.integration.jira

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

fun buildCreateIssueBody(
    projectKey: String,
    summary: String,
    description: String? = null,
    issueType: String = "Task",
    assigneeAccountId: String? = null,
    priority: String? = null,
    dueDate: String? = null,
): JsonObject = buildJsonObject {
    putJsonObject("fields") {
        putJsonObject("project") { put("key", projectKey) }
        put("summary", summary)
        putJsonObject("issuetype") { put("name", issueType) }
        if (!assigneeAccountId.isNullOrBlank()) {
            putJsonObject("assignee") { put("accountId", assigneeAccountId) }
        }
        if (!description.isNullOrBlank()) {
            put("description", adfDocument(description))
        }
        if (!priority.isNullOrBlank()) {
            putJsonObject("priority") { put("name", priority) }
        }
        if (!dueDate.isNullOrBlank()) {
            put("duedate", dueDate)
        }
    }
}

fun buildCommentBody(text: String): JsonObject = buildJsonObject {
    put("body", adfDocument(text))
}

fun buildCreateProjectBody(
    key: String,
    name: String,
    leadAccountId: String,
): JsonObject = buildJsonObject {
    put("key", key)
    put("name", name)
    put("projectTypeKey", "software")
    put("projectTemplateKey", KANBAN_TEMPLATE_KEY)
    put("leadAccountId", leadAccountId)
    put("assigneeType", "PROJECT_LEAD")
}

private const val KANBAN_TEMPLATE_KEY = "com.pyxis.greenhopper.jira:gh-simplified-kanban-classic"

fun buildTransitionBody(transitionId: String): JsonObject = buildJsonObject {
    putJsonObject("transition") { put("id", transitionId) }
}

private fun adfDocument(text: String): JsonObject = buildJsonObject {
    put("type", "doc")
    put("version", 1)
    putJsonArray("content") {
        text.lines().filter { it.isNotBlank() }.forEach { line ->
            add(
                buildJsonObject {
                    put("type", "paragraph")
                    putJsonArray("content") {
                        add(
                            buildJsonObject {
                                put("type", "text")
                                put("text", line)
                            }
                        )
                    }
                }
            )
        }
    }
}
