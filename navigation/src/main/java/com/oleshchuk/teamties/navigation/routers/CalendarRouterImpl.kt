package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.feature.calendar.presentation.CalendarRouter
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class CalendarRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
) : CalendarRouter {

    override fun navigateUp() {
        appRouter.goBack()
    }

}
