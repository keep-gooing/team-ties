package com.oleshchuk.teamties.e2e

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.oleshchuk.teamties.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TasksAndSearchEndToEndTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = AppRobot(compose)

    @Test
    fun myTasks_showsIssuesFromJira() {
        ActivityScenario.launch(MainActivity::class.java).use {
            app.signInToHome()

            app.openFromHome("My Tasks")

            app.waitForText("PROJ-", substring = true, timeoutMillis = AppRobot.NETWORK_TIMEOUT)
        }
    }

    @Test
    fun searchByTaskKey_findsTheTask() {
        ActivityScenario.launch(MainActivity::class.java).use {
            app.signInToHome()

            app.openFromHome("Search")
            app.waitForText("What you can find")
            compose.onNode(hasSetTextAction()).performTextInput("PROJ-1")

            app.waitForText("PROJ-1 —", substring = true, timeoutMillis = AppRobot.NETWORK_TIMEOUT)
            app.waitForText("Tasks ·", substring = true)
        }
    }
}
