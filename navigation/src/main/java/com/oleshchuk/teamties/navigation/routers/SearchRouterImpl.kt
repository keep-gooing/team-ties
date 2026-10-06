package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.search.presentation.SearchRouter
import com.oleshchuk.teamties.navigation.ChatRoute
import com.oleshchuk.teamties.navigation.TaskDetailsRoute
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class SearchRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
) : SearchRouter {

    override fun navigateUp() {
        appRouter.goBack()
    }

    override fun openTask(taskKey: String) {
        appRouter.launch(TaskDetailsRoute(taskKey))
    }

    override fun openMessage(chatId: Id, messageId: Id) {
        appRouter.launch(ChatRoute(chatId.value, "Chat"))
    }

}
