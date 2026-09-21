package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.feature.search.presentation.SearchRouter
import com.oleshchuk.teamties.navigation.ChatsRoute
import com.oleshchuk.teamties.navigation.TasksRoute
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class SearchRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
) : SearchRouter {

    override fun navigateUp() {
        appRouter.goBack()
    }

    // No task-detail screen yet — navigate to the tasks list. A deep link to the
    // specific issue is a follow-up.
    override fun openTask(taskKey: String) {
        appRouter.launch(TasksRoute)
    }

    // No per-room message screen yet — navigate to the chats list. Opening the
    // specific room/event is a follow-up once chats are backed by Matrix.
    override fun openMessage(roomId: String, eventId: String) {
        appRouter.launch(ChatsRoute)
    }

}
