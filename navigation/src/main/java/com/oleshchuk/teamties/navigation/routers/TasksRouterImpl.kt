package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.feature.tasks.presentation.TasksRouter
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class TasksRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
) : TasksRouter {

    override fun navigateUp() {
        appRouter.goBack()
    }

}
