package com.oleshchuk.teamties.navigation

import androidx.navigation3.runtime.NavBackStack
import com.oleshchuk.teamties.core.essentials.datetime.DateTimeProvider
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.navigation.base.AppRouter
import com.oleshchuk.teamties.navigation.base.impl.NavComponentAppRouter
import com.oleshchuk.teamties.navigation.routers.CalendarRouterImpl
import com.oleshchuk.teamties.navigation.routers.ChatsRouterImpl
import com.oleshchuk.teamties.navigation.routers.DirectoryRouterImpl
import com.oleshchuk.teamties.navigation.routers.HomeRouterImpl
import com.oleshchuk.teamties.navigation.routers.InitRouterImpl
import com.oleshchuk.teamties.navigation.routers.SearchRouterImpl
import com.oleshchuk.teamties.navigation.routers.SignUpRouterImpl
import com.oleshchuk.teamties.navigation.routers.TasksRouterImpl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZonedDateTime

class RoutersTest {

    private val calls = mutableListOf<String>()

    private val appRouter = object : AppRouter {
        override fun launch(route: Route) {
            calls += "launch $route"
        }

        override fun restart(route: Route) {
            calls += "restart $route"
        }

        override fun replace(route: Route) {
            calls += "replace $route"
        }

        override fun goBack() {
            calls += "back"
        }
    }

    @Test
    fun `GIVEN feature routers WHEN navigating THEN app router receives matching routes`() {
        ChatsRouterImpl(appRouter).run {
            navigateUp()
            openChat("!a", "Team")
            launchTasks()
            openTask("PROJ-1")
            launchDirectory()
            launchCalendar()
            launchSearch()
        }
        CalendarRouterImpl(appRouter).navigateUp()
        DirectoryRouterImpl(appRouter).run {
            navigateUp()
            openEmployee("7")
            openChat("!b", "Bob")
        }
        HomeRouterImpl(appRouter).run {
            launchChats()
            launchDirectory()
            launchTasks()
            launchCalendar()
            launchSearch()
            launchSignIn()
        }
        InitRouterImpl(appRouter).run {
            launchSignIn()
            launchHome()
        }
        SearchRouterImpl(appRouter).run {
            navigateUp()
            openTask("PROJ-2")
            openMessage(Id("!c"), "Carol")
            launchTasks()
            launchCreateTask()
            launchChats()
            launchDirectory()
            launchCalendar()
        }
        SignUpRouterImpl(appRouter).run {
            launchCongrats()
            goBackToSignIn()
        }
        TasksRouterImpl(appRouter).run {
            navigateUp()
            openTask("PROJ-3")
            launchCreateTask()
            showCreatedTask("PROJ-4")
            openChat(Id("!d"), "Dave")
        }

        assertEquals(
            listOf(
                "back", "launch ${ChatRoute("!a", "Team")}", "launch $TasksRoute", "launch ${TaskDetailsRoute("PROJ-1")}",
                "launch $DirectoryRoute", "launch $CalendarRoute", "launch $SearchRoute",
                "back",
                "back", "launch ${EmployeeRoute("7")}", "launch ${ChatRoute("!b", "Bob")}",
                "launch $ChatsRoute", "launch $DirectoryRoute", "launch $TasksRoute", "launch $CalendarRoute",
                "launch $SearchRoute", "restart $SignInRoute",
                "restart $SignInRoute", "restart $HomeRoute",
                "back", "launch ${TaskDetailsRoute("PROJ-2")}", "launch ${ChatRoute("!c", "Carol")}", "launch $TasksRoute",
                "launch $CreateTaskRoute", "launch $ChatsRoute", "launch $DirectoryRoute", "launch $CalendarRoute",
                "replace $CongratsRoute", "back",
                "back", "launch ${TaskDetailsRoute("PROJ-3")}", "launch $CreateTaskRoute",
                "replace ${TaskDetailsRoute("PROJ-4")}", "launch ${ChatRoute("!d", "Dave")}",
            ),
            calls,
        )
    }

    @Test
    fun `GIVEN back stack router WHEN actions are spaced out THEN stack changes and fast repeats are ignored`() {
        var now = 1_000L
        val clock = object : DateTimeProvider {
            override fun now(): ZonedDateTime = ZonedDateTime.now()
            override fun currentTimeMillis(): Long = now
        }
        val backStack = NavBackStack<Route>(InitRoute)
        val router = NavComponentAppRouter(backStack, clock)

        router.launch(HomeRoute)
        router.launch(ChatsRoute)
        now += 600
        router.launch(ChatsRoute)
        now += 600
        router.replace(SearchRoute)
        now += 600
        router.goBack()
        now += 600
        router.restart(SignInRoute)

        assertEquals(listOf(SignInRoute), backStack.toList())
        assertTrue(router.isRoot(SignInRoute))
        assertFalse(router.isRoot(HomeRoute))
    }

}
