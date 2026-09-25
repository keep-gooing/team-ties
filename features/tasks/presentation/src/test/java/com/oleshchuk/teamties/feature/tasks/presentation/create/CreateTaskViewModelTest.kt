package com.oleshchuk.teamties.feature.tasks.presentation.create

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.presentation.TasksRouter
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CreateTaskViewModelTest : AbstractViewModelTest<CreateTaskViewModel>() {

    @RelaxedMockK
    private lateinit var createTaskUseCase: CreateTaskUseCase

    @RelaxedMockK
    private lateinit var router: TasksRouter

    @RelaxedMockK
    private lateinit var findSimilarTasksUseCase: FindSimilarTasksUseCase

    override fun createViewModel() =
        CreateTaskViewModel(createTaskUseCase, findSimilarTasksUseCase, TaskDraftParser(), router)

    @Test
    fun `blank summary flags the field and does not call Jira`() = runFlowTest {
        val collector = viewModel.stateFlow.startCollecting()

        viewModel.onSummaryChange("   ")
        viewModel.create()

        assertTrue(collector.lastItem.showSummaryError)
        coVerify(exactly = 0) { createTaskUseCase(any<NewTask>()) }

        viewModel.onSummaryChange("Fix")
        assertFalse(collector.lastItem.showSummaryError)
    }

    @Test
    fun `creates the task with all fields and opens it`() = runFlowTest {
        val due = LocalDate.of(2026, 10, 20)
        coEvery { createTaskUseCase(any<NewTask>()) } returns
            TaskCreation(Task.Default(Id("1"), "PROJ-9", "Prepare demo", TaskStatus("To Do")))
        viewModel.stateFlow.startCollecting()

        viewModel.onSummaryChange("Prepare demo")
        viewModel.onDescriptionChange("Slides + live run")
        viewModel.onPriorityChange(TaskPriority.HIGH)
        viewModel.onDueDateChange(due)
        viewModel.create()

        coVerify(exactly = 1) {
            createTaskUseCase(NewTask("Prepare demo", "Slides + live run", TaskPriority.HIGH, due))
        }
        verify(exactly = 1) { router.showCreatedTask("PROJ-9") }
    }

    @Test
    fun `priority and date typed into the summary are picked up and removed from it`() = runFlowTest {
        coEvery { createTaskUseCase(any<NewTask>()) } returns
            TaskCreation(Task.Default(Id("1"), "PROJ-9", "Send report", TaskStatus("To Do")))
        val collector = viewModel.stateFlow.startCollecting()

        viewModel.onSummaryChange("Send report today !high")

        assertTrue(collector.lastItem.hasDetectedValues)
        assertEquals(TaskPriority.HIGH, collector.lastItem.priority)

        viewModel.create()

        coVerify(exactly = 1) {
            createTaskUseCase(NewTask("Send report", priority = TaskPriority.HIGH, dueDate = LocalDate.now()))
        }
    }

    @Test
    fun `manual choice overrides what was picked up and can clear it`() = runFlowTest {
        val collector = viewModel.stateFlow.startCollecting()

        viewModel.onSummaryChange("Send report !high")
        viewModel.onPriorityChange(null)

        assertNull(collector.lastItem.priority)
    }

    @Test
    fun `warnings keep the result on screen instead of navigating away`() = runFlowTest {
        val creation = TaskCreation(
            Task.Default(Id("1"), "PROJ-9", "Prepare demo", TaskStatus("To Do")),
            setOf(TaskCreation.Warning.EXTRAS_DROPPED),
        )
        coEvery { createTaskUseCase(any<NewTask>()) } returns creation
        val collector = viewModel.stateFlow.startCollecting()

        viewModel.onSummaryChange("Prepare demo")
        viewModel.create()

        assertEquals(creation, collector.lastItem.created)
        verify(exactly = 0) { router.showCreatedTask(any()) }

        viewModel.openCreated()
        verify(exactly = 1) { router.showCreatedTask("PROJ-9") }
    }
}
