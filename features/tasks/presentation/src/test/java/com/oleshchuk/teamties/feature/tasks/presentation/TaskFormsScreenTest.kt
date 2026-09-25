package com.oleshchuk.teamties.feature.tasks.presentation

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskTransition
import com.oleshchuk.teamties.feature.tasks.presentation.create.CreateTaskContent
import com.oleshchuk.teamties.feature.tasks.presentation.create.CreateTaskViewModel
import com.oleshchuk.teamties.feature.tasks.presentation.details.TaskDetailsContent
import com.oleshchuk.teamties.feature.tasks.presentation.details.TaskDetailsViewModel
import org.junit.Test
import java.time.LocalDate

class TaskFormsScreenTest : AbstractComposableTest() {

    private val today = LocalDate.of(2026, 10, 15)

    @Test
    fun `GIVEN empty form WHEN rendered THEN compare screenshots`() = runTest {
        setContent { CreateTaskContent(state = CreateTaskViewModel.State(), today = today) }

        takeScreenshot()
    }

    @Test
    fun `GIVEN filled form with summary error cleared WHEN rendered THEN compare screenshots`() = runTest {
        setContent {
            CreateTaskContent(
                state = CreateTaskViewModel.State(
                    summary = "Prepare the sprint demo",
                    description = "Slides and a live run on the staging backend.",
                    manualPriority = TaskPriority.HIGH,
                    priorityEdited = true,
                    manualDueDate = today.plusDays(1),
                    dueDateEdited = true,
                ),
                today = today,
            )
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN task with comments and chat link WHEN rendered THEN compare screenshots`() = runTest {
        setContent {
            TaskDetailsContent(
                details = TaskDetails(
                    task = Task.Default(
                        id = Id("10001"),
                        key = "PROJ-1",
                        title = "Fix login bug on the sign-in screen",
                        status = TaskStatus("In Progress"),
                        assignee = "Alice",
                        url = "https://acme.atlassian.net/browse/PROJ-1",
                        priority = TaskPriority.HIGHEST,
                        dueDate = today.minusDays(1),
                    ),
                    description = "Login fails with a 500 when the password contains a '+'.",
                    reporter = "Bob",
                    createdAtMillis = 0L,
                    chatId = Id("!room:localhost"),
                    transitions = listOf(
                        TaskTransition("11", "Back to To Do", TaskStatus("To Do")),
                        TaskTransition("31", "Done", TaskStatus("Done")),
                    ),
                    comments = listOf(TaskComment("1", "Bob", "Seen it on Android too.", 0L)),
                ),
                ui = TaskDetailsViewModel.UiState(commentDraft = "On it"),
                today = today,
            )
        }

        takeScreenshot()
    }
}
