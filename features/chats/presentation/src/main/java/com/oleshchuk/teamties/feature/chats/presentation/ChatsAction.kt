package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft

sealed class ChatsAction {

    data class DeleteChat(val chat: Chat) : ChatsAction()

    data class OpenChat(val chatId: Id, val title: String) : ChatsAction()

    data object CreateChat : ChatsAction()

    data object OpenTasks : ChatsAction()

    data object OpenDirectory : ChatsAction()

    data object OpenCalendar : ChatsAction()

    data object OpenSearch : ChatsAction()

    data object ToggleUnreadFilter : ChatsAction()

    data class CreateTask(val chatId: Id, val draft: TaskDraft) : ChatsAction()

}
