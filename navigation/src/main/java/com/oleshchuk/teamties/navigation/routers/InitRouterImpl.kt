package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.feature.init.presentation.InitRouter
import com.oleshchuk.teamties.navigation.HomeRoute
import com.oleshchuk.teamties.navigation.SignInRoute
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class InitRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
): InitRouter {

    override fun launchSignIn() {
        appRouter.restart(SignInRoute)
    }

    override fun launchHome() {
        appRouter.restart(HomeRoute)
    }

}
