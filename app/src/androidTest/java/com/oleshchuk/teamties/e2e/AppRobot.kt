package com.oleshchuk.teamties.e2e

import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToLog
import androidx.test.platform.app.InstrumentationRegistry

internal class AppRobot(private val compose: ComposeTestRule) {

    private val arguments = InstrumentationRegistry.getArguments()

    val login: String = arguments.getString("e2eLogin") ?: "alice"
    val password: String = arguments.getString("e2ePassword") ?: "password123"

    fun waitForText(text: String, substring: Boolean = false, timeoutMillis: Long = DEFAULT_TIMEOUT) {
        try {
            compose.waitUntil(timeoutMillis) {
                compose.onAllNodesWithText(text, substring = substring)
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
        } catch (error: ComposeTimeoutException) {
            compose.onAllNodes(isRoot()).printToLog("E2E", maxDepth = Int.MAX_VALUE)
            throw AssertionError("\"$text\" did not appear within $timeoutMillis ms", error)
        }
    }

    fun tapText(text: String, substring: Boolean = false, timeoutMillis: Long = DEFAULT_TIMEOUT) {
        waitForText(text, substring, timeoutMillis)
        compose.onAllNodesWithText(text, substring = substring).onFirst().performClick()
    }

    fun button(text: String): SemanticsNodeInteraction =
        compose.onNode(hasText(text) and hasClickAction())

    fun field(label: String): SemanticsNodeInteraction =
        compose.onNode(hasSetTextAction() and hasText(label))

    fun openSignIn() {
        tapText("Let's Go")
        waitForText("Welcome back")
    }

    fun signIn(login: String = this.login, password: String = this.password) {
        openSignIn()
        field("Login").performTextInput(login)
        field("Password").performTextInput(password)
        button("Sign In").performClick()
    }

    fun signInToHome() {
        signIn()
        waitForText(HOME_TITLE, timeoutMillis = NETWORK_TIMEOUT)
    }

    fun openFromHome(tile: String) {
        val deadline = System.currentTimeMillis() + DEFAULT_TIMEOUT
        while (isShown(HOME_TITLE)) {
            if (System.currentTimeMillis() > deadline) throw AssertionError("Tile \"$tile\" did not open")
            compose.onAllNodesWithText(tile).onFirst().performClick()
            runCatching {
                compose.waitUntil(RETRY_INTERVAL) { !isShown(HOME_TITLE) }
            }
        }
    }

    private fun isShown(text: String): Boolean =
        compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    companion object {
        const val HOME_TITLE = "Corporate Workspace"
        const val DEFAULT_TIMEOUT = 10_000L
        const val NETWORK_TIMEOUT = 30_000L
        const val RETRY_INTERVAL = 2_000L
    }
}
