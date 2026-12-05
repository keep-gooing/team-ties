package com.oleshchuk.teamties.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import org.junit.Test
import java.time.LocalDate

class TaskBadgesTest : AbstractComposableTest() {

    private val today = LocalDate.of(2026, 12, 5)

    @Test
    fun `due date text says today, tomorrow, overdue or the date`() = runTest {
        val later = today.plusDays(5)
        setContent {
            Column {
                Text(dueDateText(today, today))
                Text(dueDateText(today.plusDays(1), today))
                Text(dueDateText(later, today))
                Text(dueDateText(today.minusDays(2), today, overdue = true))
            }
        }

        onNodeWithText("Due today").assertIsDisplayed()
        onNodeWithText("Due tomorrow").assertIsDisplayed()
        onNodeWithText("Due ${ShortDate.format(later)}").assertIsDisplayed()
        onNodeWithText("Overdue · ${ShortDate.format(today.minusDays(2))}").assertIsDisplayed()
    }

    @Test
    fun `known statuses are localized and custom ones are kept as is`() = runTest {
        setContent {
            Column {
                Text("a:" + statusLabel("to do"))
                Text("b:" + statusLabel("IN PROGRESS"))
                Text("c:" + statusLabel("Done"))
                Text("d:" + statusLabel("Waiting for QA"))
            }
        }

        onNodeWithText("a:To Do").assertIsDisplayed()
        onNodeWithText("b:In Progress").assertIsDisplayed()
        onNodeWithText("c:Done").assertIsDisplayed()
        onNodeWithText("d:Waiting for QA").assertIsDisplayed()
    }
}
