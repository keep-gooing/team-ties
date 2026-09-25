package com.oleshchuk.teamties.feature.tasks.domain.entities

data class TaskStatus(
    val name: String,
) {
    val category: Category get() = Category.fromName(name)

    val nextStatusName: String?
        get() = when (category) {
            Category.TODO -> IN_PROGRESS
            Category.IN_PROGRESS -> DONE
            Category.DONE, Category.UNKNOWN -> null
        }

    companion object {
        const val TO_DO = "To Do"
        const val IN_PROGRESS = "In Progress"
        const val DONE = "Done"
    }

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

            private val TODO_NAMES = setOf("to do", "todo", "open", "backlog", "new", "selected for development")
            private val IN_PROGRESS_NAMES = setOf("in progress", "in review", "doing", "review")
            private val DONE_NAMES = setOf("done", "closed", "resolved", "complete", "completed")
        }
    }
}
