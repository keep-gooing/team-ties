package com.oleshchuk.teamties.feature.tasks.domain

import com.oleshchuk.teamties.feature.tasks.domain.entities.Task

interface FindSimilarTasksUseCase {

    suspend operator fun invoke(summary: String): List<Task>

}
