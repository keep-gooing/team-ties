package com.oleshchuk.teamties.data.tasks.entities

data class DataTaskDetails(
    val task: DataTask,
    val description: String?,
    val reporter: String?,
    val createdAt: String,
    val roomId: String?,
    val transitions: List<DataTaskTransition>,
    val comments: List<DataTaskComment>,
)

data class DataTaskTransition(
    val id: String,
    val name: String,
    val toStatus: String,
)

data class DataTaskComment(
    val id: String,
    val author: String,
    val body: String,
    val createdAt: String,
)
