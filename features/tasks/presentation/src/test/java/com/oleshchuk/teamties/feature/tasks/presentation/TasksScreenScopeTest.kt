package com.oleshchuk.teamties.feature.tasks.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.tasks.domain.AddTaskCommentUseCase
import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetMyTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetTaskDetailsUseCase
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.presentation.create.CreateTaskViewModel
import com.oleshchuk.teamties.feature.tasks.presentation.create.createTaskScreen
import com.oleshchuk.teamties.feature.tasks.presentation.details.TaskDetailsViewModel
import com.oleshchuk.teamties.feature.tasks.presentation.details.taskDetailsScreen
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Test

class TasksScreenScopeTest : AbstractComposableTest() {

    private val task = Task.Default(Id("1"), "PROJ-1", "Fix login bug", TaskStatus(TaskStatus.IN_PROGRESS))
    private val router = mockk<TasksRouter>(relaxed = true)
    private val getTaskDetails = mockk<GetTaskDetailsUseCase>()
    private val changeStatus = mockk<ChangeTaskStatusUseCase>(relaxed = true)

    @Test
    fun `GIVEN tasks screen WHEN new task clicked THEN create screen is opened`() = runTest {
        val tasks = MutableStateFlow<Container<List<Task>>>(successContainer(listOf(task)))
        val getMyTasks = mockk<GetMyTasksUseCase> { every { this@mockk.invoke() } returns tasks }
        val screen = setScreen(TasksViewModel(getMyTasks, getTaskDetails, changeStatus, router)) { tasksScreen() }

        assertEquals("My Tasks", screen.title)
        onNodeWithText("Fix login bug").assertIsDisplayed()
        onNodeWithText("New task", useUnmergedTree = true).performClick()

        verify { router.launchCreateTask() }
    }

    @Test
    fun `GIVEN create screen WHEN shown THEN form is rendered under its title`() = runTest {
        val viewModel = CreateTaskViewModel(
            mockk<CreateTaskUseCase>(relaxed = true),
            mockk<FindSimilarTasksUseCase>(relaxed = true),
            TaskDraftParser(),
            router,
        )
        val screen = setScreen(viewModel) { createTaskScreen() }

        assertEquals("New task", screen.title)
        viewModel.onSummaryChange("Write docs")
        onNodeWithText("Write docs").assertIsDisplayed()
    }

    @Test
    fun `GIVEN details screen WHEN loaded THEN task summary is shown under its key`() = runTest {
        coEvery { getTaskDetails("PROJ-1") } returns TaskDetails(task = task, description = "Steps to reproduce")
        val viewModel = TaskDetailsViewModel(getTaskDetails, changeStatus, mockk<AddTaskCommentUseCase>(relaxed = true), router)
        val screen = setScreen(viewModel) { taskDetailsScreen("PROJ-1") }

        assertEquals("PROJ-1", screen.title)
        onNodeWithText("Fix login bug").assertIsDisplayed()
    }

}
