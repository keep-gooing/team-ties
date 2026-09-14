package com.oleshchuk.teamties.feature.tasks.domain.entities

/**
 * Status of a [Task], preserving the original Jira status [name] (e.g. "In Review")
 * and deriving a coarse [category] used for UI grouping/coloring.
 */
data class TaskStatus(
    val name: String,
) {
    val category: Category get() = Category.fromName(name)

    enum class Category {
        TODO, IN_PROGRESS, DONE, UNKNOWN;

        companion object {
            fun fromName(name: String): Category {
                val normalized = name.trim().lowercase()
                return when {
                    normalized.isEmpty() -> UNKNOWN
                    normalized in TODO_NAMES -> TODO
                    normalized in DONE_NAMES -> DONE
                    normalized in IN_PROGRESS_NAMES -> IN_PROGRESS
                    else -> UNKNOWN
                }
            }

            private val TODO_NAMES = setOf("to do", "todo", "open", "backlog", "new")
            private val IN_PROGRESS_NAMES = setOf("in progress", "in review", "doing", "review")
            private val DONE_NAMES = setOf("done", "closed", "resolved", "complete", "completed")
        }
    }
}
