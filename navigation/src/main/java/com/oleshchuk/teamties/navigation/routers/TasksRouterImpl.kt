package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.presentation.TasksRouter
import com.oleshchuk.teamties.navigation.ChatRoute
import com.oleshchuk.teamties.navigation.CreateTaskRoute
import com.oleshchuk.teamties.navigation.TaskDetailsRoute
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class TasksRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
) : TasksRouter {

    override fun navigateUp() {
        appRouter.goBack()
    }

    override fun openTask(taskKey: String) {
        appRouter.launch(TaskDetailsRoute(taskKey))
    }

    override fun launchCreateTask() {
        appRouter.launch(CreateTaskRoute)
    }

    override fun showCreatedTask(taskKey: String) {
        appRouter.replace(TaskDetailsRoute(taskKey))
    }

    override fun openChat(chatId: Id, title: String) {
        appRouter.launch(ChatRoute(chatId.value, title))
    }

}
