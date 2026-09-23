package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.feature.directory.presentation.DirectoryRouter
import com.oleshchuk.teamties.navigation.ChatRoute
import com.oleshchuk.teamties.navigation.EmployeeRoute
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class DirectoryRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
) : DirectoryRouter {

    override fun navigateUp() {
        appRouter.goBack()
    }

    override fun openEmployee(employeeId: String) {
        appRouter.launch(EmployeeRoute(employeeId))
    }

    override fun openChat(chatId: String, title: String) {
        appRouter.launch(ChatRoute(chatId, title))
    }

}
