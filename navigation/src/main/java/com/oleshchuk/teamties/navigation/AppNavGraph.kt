package com.oleshchuk.teamties.navigation

import com.oleshchuk.teamties.feature.init.presentation.initScreen
import com.oleshchuk.teamties.feature.signin.presentation.signInScreen
import com.oleshchuk.teamties.feature.signup.presentation.congratsScreen
import com.oleshchuk.teamties.navigation.base.ExtendedNavGraphBuilder
import com.oleshchuk.teamties.navigation.base.composable
import com.oleshchuk.teamties.feature.signup.presentation.signUpScreen
import com.oleshchuk.teamties.feature.chats.presentation.chatRoomScreen
import com.oleshchuk.teamties.feature.chats.presentation.chatsScreen
import com.oleshchuk.teamties.feature.tasks.presentation.tasksScreen
import com.oleshchuk.teamties.feature.directory.presentation.directoryScreen
import com.oleshchuk.teamties.feature.directory.presentation.employeeScreen
import com.oleshchuk.teamties.feature.calendar.presentation.calendarScreen
import com.oleshchuk.teamties.feature.search.presentation.searchScreen

fun ExtendedNavGraphBuilder.buildAppNavGraph() {
    composable<ChatsRoute> { chatsScreen() }
    composable<ChatRoute> { route -> chatRoomScreen(route.chatId, route.title) }
    composable<TasksRoute> { tasksScreen() }
    composable<DirectoryRoute> { directoryScreen() }
    composable<EmployeeRoute> { route -> employeeScreen(route.employeeId) }
    composable<CalendarRoute> { calendarScreen() }
    composable<SearchRoute> { searchScreen() }
    composable<SignUpRoute> { signUpScreen() }
    composable<InitRoute> { initScreen() }
    composable<SignInRoute> { signInScreen() }
    composable<CongratsRoute> { congratsScreen() }
}
