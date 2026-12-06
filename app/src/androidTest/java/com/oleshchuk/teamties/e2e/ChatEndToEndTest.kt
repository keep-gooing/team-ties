package com.oleshchuk.teamties.e2e

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.oleshchuk.teamties.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChatEndToEndTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = AppRobot(compose)

    @Test
    fun directoryStartChat_opensConversationWithEmployee() {
        ActivityScenario.launch(MainActivity::class.java).use {
            app.signInToHome()

            openChatWith(COMPANION)

            app.field("Message").assertExists()
        }
    }

    @Test
    fun messageMovedToTasks_createsJiraIssue() {
        ActivityScenario.launch(MainActivity::class.java).use {
            app.signInToHome()
            openChatWith(COMPANION)

            val text = "E2E task ${System.currentTimeMillis()}"
            app.field("Message").performTextInput(text)
            compose.onNodeWithContentDescription("Send").performClick()
            app.waitForText(text, timeoutMillis = AppRobot.NETWORK_TIMEOUT)
            compose.waitUntil(AppRobot.NETWORK_TIMEOUT) {
                compose.onAllNodesWithContentDescription("Sending").fetchSemanticsNodes().isEmpty()
            }

            compose.onAllNodesWithText(text).onLast().performTouchInput { longClick() }
            app.tapText("Move to tasks")
            app.waitForText("New task from chat")
            app.button("Create task").performScrollTo().performClick()

            app.waitForText("Created PROJ-", substring = true, timeoutMillis = AppRobot.NETWORK_TIMEOUT)
        }
    }

    private fun openChatWith(name: String) {
        app.openFromHome("Contacts")
        app.waitForText("Directory")
        compose.onNode(hasSetTextAction()).performTextInput(name.substringBefore(' '))
        app.tapText(name, timeoutMillis = AppRobot.NETWORK_TIMEOUT)
        app.tapText("Start chat")
        app.waitForText("Message", timeoutMillis = AppRobot.NETWORK_TIMEOUT)
    }

    private companion object {
        const val COMPANION = "Bob Brown"
    }
}
