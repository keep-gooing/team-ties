package com.oleshchuk.teamties.navigation.routers

import android.content.Context
import android.widget.Toast
import com.oleshchuk.teamties.feature.signin.presentation.SignInRouter
import com.oleshchuk.teamties.navigation.SignUpRoute
import com.oleshchuk.teamties.navigation.base.AppRouter
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SignInRouterImpl @Inject constructor(
    private val appRouter: AppRouter,
    @param:ApplicationContext private val context: Context,
): SignInRouter {

    // todo: launch real screens

    override fun launchTermsAndConditions() {
        Toast.makeText(context, "ToDo: Launch Terms and Conditions screen", Toast.LENGTH_SHORT).show()
    }

    override fun launchPrivacyPolicy() {
        Toast.makeText(context, "ToDo: Launch Privacy Policy screen", Toast.LENGTH_SHORT).show()
    }

    override fun launchMain() {
        Toast.makeText(context, "ToDo: Launch Main screen", Toast.LENGTH_SHORT).show()
    }

    override fun launchSignUp() {
        appRouter.launch(SignUpRoute)
    }

}
