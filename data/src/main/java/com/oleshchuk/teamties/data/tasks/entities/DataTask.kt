package com.oleshchuk.teamties.data.tasks.entities

data class DataTask(
    val id: String,
    val key: String,
    val title: String,
    val status: String,
    val assignee: String?,
    val url: String,
    val updatedAt: String,
    val priority: String? = null,
    val dueDate: String? = null,
    val warnings: List<String> = emptyList(),
)
