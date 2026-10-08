package com.oleshchuk.teamties.feature.tasks.domain.entities

data class TaskCreation(
    val task: Task,
    val warnings: Set<Warning> = emptySet(),
) {

    enum class Warning {
        EXTRAS_DROPPED,
        CHAT_SYNC_UNAVAILABLE,
        STATUS_NOT_APPLIED,
    }

}
