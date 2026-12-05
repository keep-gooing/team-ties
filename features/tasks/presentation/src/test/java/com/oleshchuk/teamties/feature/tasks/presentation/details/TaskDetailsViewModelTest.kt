package com.oleshchuk.teamties.feature.tasks.presentation.details

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.tasks.domain.AddTaskCommentUseCase
import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetTaskDetailsUseCase
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskTransition
import com.oleshchuk.teamties.feature.tasks.domain.exceptions.TasksUnavailableException
import com.oleshchuk.teamties.feature.tasks.presentation.TasksRouter
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskDetailsViewModelTest : AbstractViewModelTest<TaskDetailsViewModel>() {

    @MockK
    private lateinit var getTaskDetailsUseCase: GetTaskDetailsUseCase

    @RelaxedMockK
    private lateinit var changeTaskStatusUseCase: ChangeTaskStatusUseCase

    @MockK
    private lateinit var addTaskCommentUseCase: AddTaskCommentUseCase

    @RelaxedMockK
    private lateinit var router: TasksRouter

    private val start = TaskTransition("21", "Start", TaskStatus("In Progress"))
    private val details = TaskDetails(
        task = Task.Default(Id("1"), "PROJ-1", "Fix login", TaskStatus("To Do")),
        chatId = Id("!room:localhost"),
        transitions = listOf(start),
    )

    override fun createViewModel() =
        TaskDetailsViewModel(getTaskDetailsUseCase, changeTaskStatusUseCase, addTaskCommentUseCase, router)

    private fun loaded(): TaskDetails = (viewModel.stateFlow.value as Container.Success).value

    @Test
    fun `loads task details once per key`() = runTest {
        coEvery { getTaskDetailsUseCase("PROJ-1") } returns details

        viewModel.load("PROJ-1")
        viewModel.load("PROJ-1")

        assertEquals(details, loaded())
        coVerify(exactly = 1) { getTaskDetailsUseCase("PROJ-1") }
    }

    @Test
    fun `failed load shows the error`() = runTest {
        val error = TasksUnavailableException()
        coEvery { getTaskDetailsUseCase(any()) } throws error

        viewModel.load("PROJ-1")

        assertSame(error, (viewModel.stateFlow.value as Container.Error).exception)
    }

    @Test
    fun `silent reload keeps the current details on screen`() = runTest {
        coEvery { getTaskDetailsUseCase("PROJ-1") } returns details
        viewModel.load("PROJ-1")
        val gate = CompletableDeferred<TaskDetails>()
        coEvery { getTaskDetailsUseCase("PROJ-1") } coAnswers { gate.await() }

        viewModel.reload(silently = true)

        val state = viewModel.stateFlow.value as Container.Success
        assertEquals(details, state.value)
        assertTrue(state.isLoadingInBackground)
        gate.complete(details.copy(description = "Updated"))
        assertEquals("Updated", loaded().description)
    }

    @Test
    fun `reload before any load does nothing`() = runTest {
        viewModel.reload()

        assertTrue(viewModel.stateFlow.value is Container.Pending)
        coVerify(exactly = 0) { getTaskDetailsUseCase(any()) }
    }

    @Test
    fun `transition changes the status and refetches the task`() = runTest {
        coEvery { getTaskDetailsUseCase("PROJ-1") } returnsMany listOf(
            details,
            details.copy(task = Task.Default(Id("1"), "PROJ-1", "Fix login", TaskStatus("In Progress"))),
        )
        viewModel.load("PROJ-1")

        viewModel.transition(start)

        coVerify(exactly = 1) { changeTaskStatusUseCase("PROJ-1", "In Progress") }
        assertEquals("In Progress", loaded().task.status.name)
        assertNull(viewModel.uiFlow.value.pendingTransitionId)
    }

    @Test
    fun `second transition while one is pending is ignored`() = runTest {
        coEvery { getTaskDetailsUseCase("PROJ-1") } returns details
        viewModel.load("PROJ-1")
        val gate = CompletableDeferred<Task>()
        coEvery { changeTaskStatusUseCase(any(), any()) } coAnswers { gate.await() }

        viewModel.transition(start)
        assertEquals("21", viewModel.uiFlow.value.pendingTransitionId)
        viewModel.transition(start)
        gate.complete(details.task)

        coVerify(exactly = 1) { changeTaskStatusUseCase(any(), any()) }
    }

    @Test
    fun `failed transition is reported and keeps the old details`() = runTest {
        coEvery { getTaskDetailsUseCase("PROJ-1") } returns details
        viewModel.load("PROJ-1")
        val error = TasksUnavailableException("No transition")
        coEvery { changeTaskStatusUseCase(any(), any()) } throws error

        viewModel.transition(start)

        verify(exactly = 1) { exceptionHandler.handleException(error) }
        assertEquals(details, loaded())
        assertNull(viewModel.uiFlow.value.pendingTransitionId)
    }

    @Test
    fun `sent comment is appended and the draft is cleared`() = runTest {
        coEvery { getTaskDetailsUseCase("PROJ-1") } returns details
        val comment = TaskComment("1", "Olha", "On it", 0L)
        coEvery { addTaskCommentUseCase("PROJ-1", "On it") } returns comment
        viewModel.load("PROJ-1")

        viewModel.onCommentDraftChange("On it")
        viewModel.sendComment()

        assertEquals(listOf(comment), loaded().comments)
        assertEquals("", viewModel.uiFlow.value.commentDraft)
        assertFalse(viewModel.uiFlow.value.isSendingComment)
    }

    @Test
    fun `blank comment is not sent`() = runTest {
        coEvery { getTaskDetailsUseCase("PROJ-1") } returns details
        viewModel.load("PROJ-1")

        viewModel.onCommentDraftChange("   ")
        viewModel.sendComment()

        coVerify(exactly = 0) { addTaskCommentUseCase(any(), any()) }
    }

    @Test
    fun `failed comment keeps the draft so it can be retried`() = runTest {
        coEvery { getTaskDetailsUseCase("PROJ-1") } returns details
        coEvery { addTaskCommentUseCase(any(), any()) } throws TasksUnavailableException()
        viewModel.load("PROJ-1")

        viewModel.onCommentDraftChange("On it")
        viewModel.sendComment()

        assertEquals("On it", viewModel.uiFlow.value.commentDraft)
        assertTrue(loaded().comments.isEmpty())
        assertFalse(viewModel.uiFlow.value.isSendingComment)
    }

    @Test
    fun `open chat uses the linked room and does nothing without one`() = runTest {
        coEvery { getTaskDetailsUseCase("PROJ-1") } returns details
        coEvery { getTaskDetailsUseCase("PROJ-2") } returns details.copy(chatId = null)

        viewModel.load("PROJ-1")
        viewModel.openChat()
        viewModel.load("PROJ-2")
        viewModel.openChat()

        verify(exactly = 1) { router.openChat(Id("!room:localhost"), "PROJ-1") }
    }
}
