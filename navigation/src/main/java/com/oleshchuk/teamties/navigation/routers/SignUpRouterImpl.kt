
package com.oleshchuk.teamties.navigation.routers

import com.oleshchuk.teamties.feature.signup.presentation.SignUpRouter
import com.oleshchuk.teamties.navigation.CongratsRoute
import com.oleshchuk.teamties.navigation.base.AppRouter
import javax.inject.Inject

class SignUpRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
): SignUpRouter {

    override fun launchCongrats() {
        appRouter.replace(CongratsRoute)
    }

    override fun goBackToSignIn() {
        appRouter.goBack()
    }

}
