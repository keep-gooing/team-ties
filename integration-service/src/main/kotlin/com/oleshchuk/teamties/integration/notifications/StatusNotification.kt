package com.oleshchuk.teamties.integration.notifications

fun formatStatusUpdate(key: String, newStatus: String, url: String): String =
    buildString {
        append("🔔 ").append(key).append(" → ").append(newStatus)
        if (url.isNotBlank()) {
            append('\n').append(url)
        }
    }

fun formatTaskCreated(key: String, title: String, status: String, priority: String?, dueDate: String?, url: String): String =
    buildString {
        append("✅ ").append(key).append(" — ").append(title)
        val details = listOfNotNull(
            status.takeIf { it.isNotBlank() },
            priority?.takeIf { it.isNotBlank() },
            dueDate?.takeIf { it.isNotBlank() }?.let { "due $it" },
        )
        if (details.isNotEmpty()) {
            append('\n').append(details.joinToString(" · "))
        }
        if (url.isNotBlank()) {
            append('\n').append(url)
        }
    }
