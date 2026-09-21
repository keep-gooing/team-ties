package com.oleshchuk.teamties.feature.search.presentation

interface SearchRouter {

    fun navigateUp()

    /** Navigate to the task identified by [taskKey]. */
    fun openTask(taskKey: String)

    /** Navigate to the message [eventId] in room [roomId]. */
    fun openMessage(roomId: String, eventId: String)
}
