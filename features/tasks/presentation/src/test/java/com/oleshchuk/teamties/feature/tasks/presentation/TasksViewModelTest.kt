package com.oleshchuk.teamties.feature.tasks.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.core.flowtest.FlowTestScope
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetMyTasksUseCase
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
            )
        )
    )

    override fun createViewModel(): TasksViewModel {
        every { getMyTasksUseCase.invoke() } returns tasksFlow
        return TasksViewModel(getMyTasksUseCase, changeTaskStatusUseCase, router)
    }

    @Test
    fun `open tasks with the nearest due date come first and done tasks last`() = runFlowTest {
        val state = startCollectingState().lastItem.unwrap()

        assertEquals(listOf("PROJ-4", "PROJ-3", "PROJ-2", "PROJ-1"), state.tasks.map { it.key })
    }

    @Test
    fun `counts every filter and narrows the list on selection`() = runFlowTest {
        val collector = startCollectingState()

        viewModel.executeAction(TasksAction.SelectFilter(TaskFilter.TODO))

        val state = collector.lastItem.unwrap()
        assertEquals(TaskFilter.TODO, state.filter)
        assertEquals(listOf("PROJ-4", "PROJ-2"), state.tasks.map { it.key })
        assertEquals(4, state.counts[TaskFilter.ALL])
        assertEquals(2, state.counts[TaskFilter.TODO])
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
    fun `open and create actions go through the router`() = runFlowTest {
        viewModel.executeAction(TasksAction.OpenTask("PROJ-2"))
        viewModel.executeAction(TasksAction.CreateTask)

        verify(exactly = 1) { router.openTask("PROJ-2") }
        verify(exactly = 1) { router.launchCreateTask() }
    }

    private fun FlowTestScope.startCollectingState() = viewModel.stateFlow.startCollecting()

    private fun task(key: String, status: String, due: LocalDate? = null) =
        Task.Default(Id(key), key, "Task $key", TaskStatus(status), dueDate = due)
}
