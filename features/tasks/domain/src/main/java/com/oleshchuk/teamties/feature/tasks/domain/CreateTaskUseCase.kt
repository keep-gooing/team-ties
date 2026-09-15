package com.oleshchuk.teamties.feature.tasks.domain

import com.oleshchuk.teamties.feature.tasks.domain.entities.Task

interface CreateTaskUseCase {

    /**
     * Create a Jira task from a chat message in room [roomId].
     */
    suspend operator fun invoke(
        roomId: String,
        summary: String,
        description: String? = null,
    ): Task

}
