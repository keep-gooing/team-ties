package com.oleshchuk.teamties.feature.search.presentation

import com.oleshchuk.teamties.core.essentials.entities.Id

interface SearchRouter {

    fun navigateUp()

    fun openTask(taskKey: String)

    fun openMessage(chatId: Id, messageId: Id)
}
