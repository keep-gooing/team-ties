package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.core.essentials.entities.Id

/**
 * Actions executed by [chatsScreen].
 */
sealed class ChatsAction {

    /**
     * Delete a chat with the specified [chatId].
     */
    data class DeleteChat(val chatId: Id) : ChatsAction()

    /**
     * Open the conversation with the specified [chatId].
     */
    data class OpenChat(val chatId: Id, val title: String) : ChatsAction()

    /**
     * Open the directory to pick somebody to start a new chat with.
     */
    data object CreateChat : ChatsAction()

    /**
     * Open the "My Tasks" screen.
     */
    data object OpenTasks : ChatsAction()

    /**
     * Open the employee directory.
     */
    data object OpenDirectory : ChatsAction()

    /**
     * Open the calendar.
     */
    data object OpenCalendar : ChatsAction()

    /**
     * Open cross-cutting search.
     */
    data object OpenSearch : ChatsAction()

    /**
     * Create a Jira task from a chat, linked to the chat's room.
     */
    data class CreateTask(val roomId: String, val summary: String) : ChatsAction()

}
