package com.oleshchuk.teamties.integration.notifications

data class StatusTransition(val from: String, val to: String)

fun formatStatusTransitions(key: String, transitions: List<StatusTransition>, url: String): String =
    buildString {
        transitions.forEachIndexed { index, transition ->
            if (index > 0) append('\n')
            append("🔔 ").append(key).append(": ")
            if (transition.from.isNotBlank()) append(transition.from).append(" → ")
            append(transition.to)
        }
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
