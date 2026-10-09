package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.search.presentation.SearchRouter
import com.oleshchuk.teamties.navigation.CalendarRoute
import com.oleshchuk.teamties.navigation.ChatRoute
import com.oleshchuk.teamties.navigation.ChatsRoute
import com.oleshchuk.teamties.navigation.CreateTaskRoute
import com.oleshchuk.teamties.navigation.DirectoryRoute
import com.oleshchuk.teamties.navigation.TaskDetailsRoute
import com.oleshchuk.teamties.navigation.TasksRoute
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

    override fun openMessage(chatId: Id, chatTitle: String) {
        appRouter.launch(ChatRoute(chatId.value, chatTitle))
    }

    override fun launchTasks() {
        appRouter.launch(TasksRoute)
    }

    override fun launchCreateTask() {
        appRouter.launch(CreateTaskRoute)
    }

    override fun launchChats() {
        appRouter.launch(ChatsRoute)
    }

    override fun launchDirectory() {
        appRouter.launch(DirectoryRoute)
    }

    override fun launchCalendar() {
        appRouter.launch(CalendarRoute)
    }

}
