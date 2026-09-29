package com.oleshchuk.teamties.feature.chats.presentation.tasks

import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation

sealed interface TaskCreationEvent {

    data class Created(val creation: TaskCreation) : TaskCreationEvent

    data object Failed : TaskCreationEvent

}
