package com.oleshchuk.teamties.data.tasks.entities

data class DataNewTask(
    val summary: String,
    val description: String? = null,
    val priority: String? = null,
    val dueDate: String? = null,
    val roomId: String? = null,
    val status: String? = null,
    val assignToMe: Boolean = true,
)
