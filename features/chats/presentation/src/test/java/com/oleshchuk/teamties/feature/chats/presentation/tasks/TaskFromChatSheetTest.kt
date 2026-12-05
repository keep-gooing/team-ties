package com.oleshchuk.teamties.feature.chats.presentation.tasks

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.chats.presentation.R
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TaskFromChatSheetTest : AbstractComposableTest() {

    private val today = LocalDate.of(2026, 12, 5)
    private val parser = TaskDraftParser()

    private fun AbstractComposableTest.ComposeTestScope.showSheet(
        initialDraft: TaskDraft,
        source: TaskSource? = null,
        similar: List<Task> = emptyList(),
        onOpenTask: ((String) -> Unit)? = null,
        onCreate: (TaskDraft) -> Unit,
    ) = setContent {
        TaskFromChatSheet(
            initialDraft = initialDraft,
            parseDraft = { parser.parse(it, today) },
            findSimilar = { similar },
            onCreate = onCreate,
            onDismiss = {},
            source = source,
            onOpenTask = onOpenTask,
            today = today,
        )
    }

    private fun AbstractComposableTest.ComposeTestScope.clickCreate() {
        onNodeWithText(context.getString(R.string.chats_create_task_confirm)).performScrollTo().performClick()
    }

    @Test
    fun `create sends the edited draft with notes, quote, priority, due date, status and assignee`() = runTest {
        var created: TaskDraft? = null
        showSheet(
            initialDraft = TaskDraft("Fix login", description = "> Bob: login is broken"),
            source = TaskSource("Bob", "login is broken"),
        ) { created = it }

        onNodeWithText(context.getString(R.string.chats_create_task_notes)).performTextInput("Reproduced on staging")
        onNodeWithText(context.getString(R.string.chats_task_priority_high)).performScrollTo().performClick()
        onNodeWithText(context.getString(R.string.chats_task_due_today)).performScrollTo().performClick()
        onNodeWithText(context.getString(R.string.chats_task_status_in_progress)).performScrollTo().performClick()
        onNodeWithText(context.getString(R.string.chats_task_assignee_none)).performScrollTo().performClick()
        clickCreate()

        assertEquals(
            TaskDraft(
                summary = "Fix login",
                description = "Reproduced on staging\n\n> Bob: login is broken",
                priority = TaskPriority.HIGH,
                dueDate = today,
                status = TaskStatus("In Progress"),
                assignToMe = false,
            ),
            created,
        )
    }

    @Test
    fun `priority typed into the summary is picked up and stripped`() = runTest {
        var created: TaskDraft? = null
        showSheet(TaskDraft("")) { created = it }

        onNodeWithText(context.getString(R.string.chats_create_task_summary)).performTextReplacement("Send report !high")
        clickCreate()

        assertEquals("Send report", created?.summary)
        assertEquals(TaskPriority.HIGH, created?.priority)
    }

    @Test
    fun `quote is left out when the source switch is turned off`() = runTest {
        var created: TaskDraft? = null
        showSheet(
            initialDraft = TaskDraft("Fix login", description = "> Bob: login is broken"),
            source = TaskSource("Bob", "login is broken"),
        ) { created = it }

        onNodeWithText(context.getString(R.string.chats_task_source_attach)).performClick()
        clickCreate()

        assertNull(created?.description)
    }

    @Test
    fun `blank summary does not create a task`() = runTest {
        var calls = 0
        showSheet(TaskDraft("   ")) { calls++ }

        clickCreate()

        assertEquals(0, calls)
    }

    @Test
    fun `similar open tasks are listed and can be opened`() = runTest {
        var opened: String? = null
        val similar = Task.Default(Id("2"), "PROJ-2", "Login fails on Android", TaskStatus("To Do"))
        showSheet(TaskDraft("Login fails"), similar = listOf(similar), onOpenTask = { opened = it }) {}

        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasText(context.getString(R.string.chats_task_similar)))
                .fetchSemanticsNodes().isNotEmpty()
        }
        onNodeWithText("PROJ-2 · Login fails on Android").performScrollTo().performClick()

        assertEquals("PROJ-2", opened)
    }

    @Test
    fun `hint is shown while there are no similar tasks`() = runTest {
        showSheet(TaskDraft("Brand new thing")) {}

        onNodeWithText(context.getString(R.string.chats_create_task_hint)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `description joins trimmed notes and quote and is null when both are empty`() {
        assertEquals("notes\n\nquote", composeDescription("  notes ", " quote "))
        assertEquals("quote", composeDescription("   ", "quote"))
        assertEquals("notes", composeDescription("notes", null))
        assertNull(composeDescription("", "  "))
    }
}
