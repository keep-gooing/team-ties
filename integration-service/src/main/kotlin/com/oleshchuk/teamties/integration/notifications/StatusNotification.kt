package com.oleshchuk.teamties.integration.notifications

/**
 * Formats a concise status-change message posted by the bot into a room:
 * issue key, the new status name, and a link to the issue.
 *
 * Pure function so the wording can be unit-tested.
 */
fun formatStatusUpdate(key: String, newStatus: String, url: String): String =
    buildString {
        append("🔔 ").append(key).append(" → ").append(newStatus)
        if (url.isNotBlank()) {
            append('\n').append(url)
        }
    }
