package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.feature.directory.presentation.DirectoryRouter
import com.oleshchuk.teamties.navigation.ChatsRoute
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

    override fun startChat(matrixUserId: String) {
        // The existing chats feature uses demo data and has no room-creation API
        // yet, so we navigate to the chats list. Wiring this to a real Matrix
        // create/open-room call is a follow-up once chats are backed by Matrix.
        appRouter.launch(ChatsRoute)
    }

}
