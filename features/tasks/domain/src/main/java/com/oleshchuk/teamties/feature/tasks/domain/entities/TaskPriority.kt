package com.oleshchuk.teamties.feature.tasks.domain.entities

enum class TaskPriority(val jiraName: String) {
    HIGHEST("Highest"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low"),
    LOWEST("Lowest");

    companion object {
        fun fromName(name: String?): TaskPriority? {
            if (name.isNullOrBlank()) return null
            return entries.firstOrNull { it.jiraName.equals(name.trim(), ignoreCase = true) }
        }
    }
}
