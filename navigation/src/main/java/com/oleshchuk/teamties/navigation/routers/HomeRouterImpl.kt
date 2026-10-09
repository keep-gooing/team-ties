package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.feature.home.presentation.HomeRouter
import com.oleshchuk.teamties.navigation.CalendarRoute
import com.oleshchuk.teamties.navigation.ChatsRoute
import com.oleshchuk.teamties.navigation.DirectoryRoute
import com.oleshchuk.teamties.navigation.SearchRoute
import com.oleshchuk.teamties.navigation.SignInRoute
import com.oleshchuk.teamties.navigation.TasksRoute
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class HomeRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
) : HomeRouter {

    override fun launchChats() {
        appRouter.launch(ChatsRoute)
    }

    override fun launchDirectory() {
        appRouter.launch(DirectoryRoute)
    }

    override fun launchTasks() {
        appRouter.launch(TasksRoute)
    }

    override fun launchCalendar() {
        appRouter.launch(CalendarRoute)
    }

    override fun launchSearch() {
        appRouter.launch(SearchRoute)
    }

    override fun launchSignIn() {
        appRouter.restart(SignInRoute)
    }

}
