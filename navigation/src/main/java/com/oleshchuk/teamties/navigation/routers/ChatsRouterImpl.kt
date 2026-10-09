
package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.feature.chats.presentation.ChatsRouter
import com.oleshchuk.teamties.navigation.CalendarRoute
import com.oleshchuk.teamties.navigation.ChatRoute
import com.oleshchuk.teamties.navigation.DirectoryRoute
import com.oleshchuk.teamties.navigation.SearchRoute
import com.oleshchuk.teamties.navigation.TaskDetailsRoute
import com.oleshchuk.teamties.navigation.TasksRoute
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class ChatsRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
): ChatsRouter {

    override fun navigateUp() {
        appRouter.goBack()
    }

    override fun openChat(chatId: String, title: String) {
        appRouter.launch(ChatRoute(chatId, title))
    }

    override fun launchTasks() {
        appRouter.launch(TasksRoute)
    }

    override fun openTask(taskKey: String) {
        appRouter.launch(TaskDetailsRoute(taskKey))
    }

    override fun launchDirectory() {
        appRouter.launch(DirectoryRoute)
    }

    override fun launchCalendar() {
        appRouter.launch(CalendarRoute)
    }

    override fun launchSearch() {
        appRouter.launch(SearchRoute)
    }

}
