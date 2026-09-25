package com.oleshchuk.teamties.feature.tasks.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.errorContainer
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.presentation.TasksViewModel.State
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import org.junit.Test
import java.time.LocalDate

class TasksScreenTest : AbstractComposableTest() {

    @Test
    fun `GIVEN tasks with different statuses WHEN loaded THEN compare screenshots`() = runTest {
        setContent { TasksScreenContent(successContainer(TestState(SampleTasks))) }

        takeScreenshot()
    }

    @Test
    fun `GIVEN to do filter selected WHEN loaded THEN compare screenshots`() = runTest {
        setContent {
            TasksScreenContent(
                successContainer(
                    TestState(
                        tasks = SampleTasks.filter(TaskFilter.TODO::matches).toImmutableList(),
                        filter = TaskFilter.TODO,
                        counts = countsOf(SampleTasks),
                    )
                )
            )
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN no tasks WHEN loaded THEN compare screenshots`() = runTest {
        setContent { TasksScreenContent(successContainer(TestState(persistentListOf()))) }

        takeScreenshot()
    }

    @Test
    fun `GIVEN loading state WHEN rendered THEN compare screenshots`() = runTest {
        setContent(autoAdvance = false) { TasksScreenContent(pendingContainer()) }

        takeScreenshot()
    }

    @Test
    fun `GIVEN error state WHEN rendered THEN compare screenshots`() = runTest {
        setContent { TasksScreenContent(errorContainer(IllegalStateException("Service unavailable"))) }

        takeScreenshot()
    }

    @androidx.compose.runtime.Composable
    private fun TasksScreenContent(container: Container<State>) {
        ContainerView(
            modifier = Modifier.fillMaxSize(),
            enablePullToRefresh = true,
            container = container,
        ) { state ->
            TasksContent(state = state)
        }
    }

    private data class TestState(
        override val tasks: ImmutableList<Task>,
        override val filter: TaskFilter = TaskFilter.ALL,
        override val counts: ImmutableMap<TaskFilter, Int> = countsOf(tasks),
        override val today: LocalDate = Today,
    ) : State

    private companion object {
        val Today: LocalDate = LocalDate.of(2026, 10, 15)

        fun countsOf(tasks: List<Task>) =
            TaskFilter.entries.associateWith { filter -> tasks.count(filter::matches) }.toImmutableMap()

        val SampleTasks: ImmutableList<Task> = persistentListOf(
            Task.Default(
                id = Id("10001"),
                key = "PROJ-1",
                title = "Fix login bug on the sign-in screen",
                status = TaskStatus("In Progress"),
                assignee = "Alice",
                priority = TaskPriority.HIGH,
                dueDate = Today.minusDays(2),
            ),
            Task.Default(
                id = Id("10002"),
                key = "PROJ-2",
                title = "Write unit tests for the tasks feature",
                status = TaskStatus("To Do"),
                priority = TaskPriority.MEDIUM,
                dueDate = Today,
            ),
            Task.Default(
                id = Id("10003"),
                key = "PROJ-3",
                title = "Release notes for v1.0",
                status = TaskStatus("Done"),
                assignee = "Bob",
                priority = TaskPriority.LOW,
                dueDate = Today.minusDays(5),
            ),
            Task.Default(
                id = Id("10004"),
                key = "PROJ-4",
                title = "Investigate flaky build",
                status = TaskStatus("Blocked"),
                assignee = "Alice",
            ),
        )
    }
}
