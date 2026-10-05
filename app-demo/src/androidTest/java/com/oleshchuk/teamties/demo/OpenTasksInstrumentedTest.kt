package com.oleshchuk.teamties.demo

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end scenario (demo build): open the "My Tasks" screen and see the list.
 *
 * The demo app uses fake repositories (no network), so the tasks list is
 * populated by [com.oleshchuk.teamties.feature.tasks.demo.DemoTasksRepository].
 * The activity is launched directly at the Tasks route via the `route` intent
 * extra supported by [MainActivity].
 *
 * Requires a connected device/emulator: `./gradlew :app-demo:connectedDebugAndroidTest`.
 */
@RunWith(AndroidJUnit4::class)
class OpenTasksInstrumentedTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun openMyTasks_showsTaskList() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, MainActivity::class.java)
            .putExtra("route", "com.oleshchuk.teamties.navigation.TasksRoute")

        ActivityScenario.launch<MainActivity>(intent).use {
            // Demo data loads with a short delay — wait for the first task to appear.
            compose.waitUntil(timeoutMillis = 10_000) {
                compose.onAllNodesWithText("PROJ-1", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText("PROJ-1", substring = true).assertIsDisplayed()
        }
    }
}
