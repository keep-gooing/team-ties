package com.oleshchuk.teamties.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.oleshchuk.teamties.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SignInEndToEndTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = AppRobot(compose)

    @Test
    fun validCredentials_openHomeScreen() {
        ActivityScenario.launch(MainActivity::class.java).use {
            app.signInToHome()

            compose.onNodeWithText("Chats").assertIsDisplayed()
            compose.onNodeWithText("My Tasks").assertIsDisplayed()
        }
    }

    @Test
    fun wrongPassword_showsErrorAndStaysOnSignIn() {
        ActivityScenario.launch(MainActivity::class.java).use {
            app.signIn(password = "wrong-${System.currentTimeMillis()}")

            app.waitForText("Invalid login and/or password", timeoutMillis = AppRobot.NETWORK_TIMEOUT)
            compose.onNodeWithText("Welcome back").assertIsDisplayed()
        }
    }
}
