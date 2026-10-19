package com.oleshchuk.teamties.feature.tasks.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.core.flowtest.FlowTestScope
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetMyTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetTaskDetailsUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskTransition
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TasksViewModelTest : AbstractViewModelTest<TasksViewModel>() {

    @MockK
    private lateinit var getMyTasksUseCase: GetMyTasksUseCase

    @MockK
    private lateinit var getTaskDetailsUseCase: GetTaskDetailsUseCase

    @RelaxedMockK
    private lateinit var changeTaskStatusUseCase: ChangeTaskStatusUseCase

    @RelaxedMockK
    private lateinit var router: TasksRouter

    private val today = LocalDate.now()
    private val tasksFlow = MutableStateFlow<Container<List<Task>>>(
        successContainer(
            listOf(
                task("PROJ-1", "Done"),
                task("PROJ-2", "To Do"),
                task("PROJ-3", "In Progress", due = today.plusDays(3)),
                task("PROJ-4", "To Do", due = today.minusDays(1)),
                task("PROJ-5", "Backlog"),
            )
        )
    )

    override fun createViewModel(): TasksViewModel {
        every { getMyTasksUseCase.invoke() } returns tasksFlow
        return TasksViewModel(getMyTasksUseCase, getTaskDetailsUseCase, changeTaskStatusUseCase, router)
    }

    @Test
    fun `open tasks with the nearest due date come first and done tasks last`() = runFlowTest {
        val state = startCollectingState().lastItem.unwrap()

        assertEquals(listOf("PROJ-4", "PROJ-3", "PROJ-2", "PROJ-5", "PROJ-1"), state.tasks.map { it.key })
    }

    @Test
    fun `counts every filter and narrows the list on selection`() = runFlowTest {
        val collector = startCollectingState()

        viewModel.executeAction(TasksAction.SelectFilter(TaskFilter.TODO))

        val state = collector.lastItem.unwrap()
        assertEquals(TaskFilter.TODO, state.filter)
        assertEquals(listOf("PROJ-4", "PROJ-2", "PROJ-5"), state.tasks.map { it.key })
        assertEquals(5, state.counts[TaskFilter.ALL])
        assertEquals(3, state.counts[TaskFilter.TODO])
        assertEquals(1, state.counts[TaskFilter.IN_PROGRESS])
        assertEquals(1, state.counts[TaskFilter.DONE])
    }

    @Test
    fun `advance moves to do to in progress and in progress to done`() = runFlowTest {
        startCollectingState()

        viewModel.executeAction(TasksAction.AdvanceStatus("PROJ-2"))
        viewModel.executeAction(TasksAction.AdvanceStatus("PROJ-3"))

        coVerify(exactly = 1) { changeTaskStatusUseCase("PROJ-2", "In Progress") }
        coVerify(exactly = 1) { changeTaskStatusUseCase("PROJ-3", "Done") }
    }

    @Test
    fun `advance on a done task does nothing`() = runFlowTest {
        startCollectingState()

        viewModel.executeAction(TasksAction.AdvanceStatus("PROJ-1"))

        coVerify(exactly = 0) { changeTaskStatusUseCase(any(), any()) }
    }

    @Test
    fun `task is pending while its status change is in flight`() = runFlowTest {
        val gate = CompletableDeferred<Task>()
        coEvery { changeTaskStatusUseCase("PROJ-2", any()) } coAnswers { gate.await() }
        val collector = startCollectingState()

        viewModel.executeAction(TasksAction.ChangeStatus("PROJ-2", "Done"))
        viewModel.executeAction(TasksAction.ChangeStatus("PROJ-2", "Done"))

        assertTrue("PROJ-2" in collector.lastItem.unwrap().pendingKeys)
        coVerify(exactly = 1) { changeTaskStatusUseCase("PROJ-2", "Done") }

        gate.complete(task("PROJ-2", "Done"))

        assertFalse("PROJ-2" in collector.lastItem.unwrap().pendingKeys)
    }

    @Test
    fun `status menu offers the real Jira transitions of the task`() = runFlowTest {
        coEvery { getTaskDetailsUseCase("PROJ-5") } returns details(
            "PROJ-5", "Backlog", "Backlog", "Selected for Development", "In Progress", "Done",
        )
        val collector = startCollectingState()

        viewModel.executeAction(TasksAction.LoadStatusOptions("PROJ-5"))

        assertEquals(
            listOf("Selected for Development", "In Progress", "Done"),
            collector.lastItem.unwrap().statusOptions["PROJ-5"],
        )
    }

    @Test
    fun `status menu falls back to other categories when transitions are unavailable`() = runFlowTest {
        coEvery { getTaskDetailsUseCase("PROJ-5") } throws IllegalStateException("offline")
        val collector = startCollectingState()

        viewModel.executeAction(TasksAction.LoadStatusOptions("PROJ-5"))

        assertEquals(listOf("In Progress", "Done"), collector.lastItem.unwrap().statusOptions["PROJ-5"])
    }

    @Test
    fun `status options are reloaded after a status change`() = runFlowTest {
        coEvery { getTaskDetailsUseCase("PROJ-5") } returns details("PROJ-5", "Backlog", "In Progress")
        val collector = startCollectingState()
        viewModel.executeAction(TasksAction.LoadStatusOptions("PROJ-5"))

        viewModel.executeAction(TasksAction.ChangeStatus("PROJ-5", "In Progress"))
        assertFalse("PROJ-5" in collector.lastItem.unwrap().statusOptions)

        viewModel.executeAction(TasksAction.LoadStatusOptions("PROJ-5"))
        coVerify(exactly = 2) { getTaskDetailsUseCase("PROJ-5") }
    }

    @Test
    fun `open and create actions go through the router`() = runFlowTest {
        viewModel.executeAction(TasksAction.OpenTask("PROJ-2"))
        viewModel.executeAction(TasksAction.CreateTask)

        verify(exactly = 1) { router.openTask("PROJ-2") }
        verify(exactly = 1) { router.launchCreateTask() }
    }

    private fun FlowTestScope.startCollectingState() = viewModel.stateFlow.startCollecting()

    private fun details(key: String, status: String, vararg targets: String) = TaskDetails(
        task = task(key, status),
        transitions = targets.map { TaskTransition(id = it, name = it, targetStatus = TaskStatus(it)) },
    )

    private fun task(key: String, status: String, due: LocalDate? = null) =
        Task.Default(Id(key), key, "Task $key", TaskStatus(status), dueDate = due)
}
