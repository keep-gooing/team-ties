package com.oleshchuk.teamties.navigation

import com.oleshchuk.teamties.feature.init.presentation.initScreen
import com.oleshchuk.teamties.feature.signin.presentation.signInScreen
import com.oleshchuk.teamties.feature.signup.presentation.congratsScreen
import com.oleshchuk.teamties.navigation.base.ExtendedNavGraphBuilder
import com.oleshchuk.teamties.navigation.base.composable
import com.oleshchuk.teamties.feature.signup.presentation.signUpScreen
import com.oleshchuk.teamties.feature.chats.presentation.chatsScreen
import com.oleshchuk.teamties.feature.tasks.presentation.tasksScreen

fun ExtendedNavGraphBuilder.buildAppNavGraph() {
    composable<ChatsRoute> { chatsScreen() }
    composable<TasksRoute> { tasksScreen() }
    composable<SignUpRoute> { signUpScreen() }
    composable<InitRoute> { initScreen() }
    composable<SignInRoute> { signInScreen() }
    composable<CongratsRoute> { congratsScreen() }
}
