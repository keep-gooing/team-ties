package com.oleshchuk.teamties.integration.jira

fun selectTransition(transitions: List<JiraTransitionDto>, targetStatus: String): JiraTransitionDto? {
    transitions.firstOrNull {
        it.to?.name.equals(targetStatus, ignoreCase = true) ||
            it.name.equals(targetStatus, ignoreCase = true)
    }?.let { return it }

    val category = statusCategoryOf(targetStatus) ?: return null
    return transitions.firstOrNull { it.to?.statusCategory?.key == category }
}

private fun statusCategoryOf(status: String): String? = when (status.trim().lowercase()) {
    "to do", "todo", "open", "backlog", "new", "selected for development" -> "new"
    "in progress", "in review", "doing", "review" -> "indeterminate"
    "done", "closed", "resolved", "complete", "completed" -> "done"
    else -> null
}
