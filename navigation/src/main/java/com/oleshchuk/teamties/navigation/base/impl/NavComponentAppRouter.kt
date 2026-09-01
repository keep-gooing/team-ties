package com.oleshchuk.teamties.navigation.base.impl

import androidx.navigation3.runtime.NavBackStack
import com.oleshchuk.teamties.core.essentials.datetime.DateTimeProvider
import com.oleshchuk.teamties.navigation.Route
import com.oleshchuk.teamties.navigation.base.AppRouter

class NavComponentAppRouter(
    private val backStack: NavBackStack<Route>,
    private val dateTimeProvider: DateTimeProvider = DateTimeProvider,
) : AppRouter {

    private var lastActionTimestampMillis = 0L

    fun isRoot(route: Route): Boolean {
        return backStack.indexOf(route) == 0
    }

    override fun launch(route: Route) = execute {
        doLaunch(route)
    }

    override fun restart(route: Route) = execute {
        backStack.clear()
        doLaunch(route)
    }

    override fun replace(route: Route) = execute {
        doGoBack()
        doLaunch(route)
    }

    override fun goBack() = execute {
        doGoBack()
    }

    private fun doLaunch(route: Route) {
        backStack.add(route)
    }

    private fun doGoBack() {
        backStack.removeLastOrNull()
    }

    private inline fun execute(action: () -> Unit) {
        val currentTimestampMillis = dateTimeProvider.currentTimeMillis()
        if (currentTimestampMillis - lastActionTimestampMillis > DEBOUNCE_PERIOD_MILLIS) {
            lastActionTimestampMillis = currentTimestampMillis
            action()
        }
    }

}

private const val DEBOUNCE_PERIOD_MILLIS = 500
