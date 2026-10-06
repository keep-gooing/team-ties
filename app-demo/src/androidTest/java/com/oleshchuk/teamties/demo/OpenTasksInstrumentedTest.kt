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
            compose.waitUntil(timeoutMillis = 10_000) {
                compose.onAllNodesWithText("PROJ-1", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText("PROJ-1", substring = true).assertIsDisplayed()
        }
    }
}
