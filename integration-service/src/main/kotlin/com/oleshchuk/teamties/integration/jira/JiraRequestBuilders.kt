package com.oleshchuk.teamties.integration.jira

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Builds the JSON body for `POST /rest/api/3/issue` (Jira Cloud REST API v3).
 * The description, when present, is wrapped in minimal Atlassian Document
 * Format (ADF), which v3 requires for rich-text fields.
 *
 * Kept as a pure function so the request shape can be unit-tested.
 */
fun buildCreateIssueBody(
    projectKey: String,
    summary: String,
    description: String? = null,
    issueType: String = "Task",
): JsonObject = buildJsonObject {
    putJsonObject("fields") {
        putJsonObject("project") { put("key", projectKey) }
        put("summary", summary)
        putJsonObject("issuetype") { put("name", issueType) }
        if (!description.isNullOrBlank()) {
            put("description", adfParagraph(description))
        }
    }
}

/** Builds the JSON body for `POST /rest/api/3/issue/{key}/transitions`. */
fun buildTransitionBody(transitionId: String): JsonObject = buildJsonObject {
    putJsonObject("transition") { put("id", transitionId) }
}

private fun adfParagraph(text: String): JsonObject = buildJsonObject {
    put("type", "doc")
    put("version", 1)
    putJsonArray("content") {
        add(
            buildJsonObject {
                put("type", "paragraph")
                putJsonArray("content") {
                    add(
                        buildJsonObject {
                            put("type", "text")
                            put("text", text)
                        }
                    )
                }
            }
        )
    }
}
