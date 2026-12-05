package com.oleshchuk.teamties.feature.directory.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.chats.domain.StartChatUseCase
import com.oleshchuk.teamties.feature.directory.domain.GetEmployeeUseCase
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.domain.exceptions.DirectoryUnavailableException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class EmployeeViewModelTest : AbstractViewModelTest<EmployeeViewModel>() {

    @MockK
    private lateinit var getEmployeeUseCase: GetEmployeeUseCase

    @MockK
    private lateinit var startChatUseCase: StartChatUseCase

    @RelaxedMockK
    private lateinit var router: DirectoryRouter

    private val employee = Employee.Default(
        id = Id("7"),
        name = "Olha Oleshchuk",
        department = "Mobile",
        role = "Android developer",
        messengerUserId = Id("@olha:localhost"),
    )

    override fun createViewModel() = EmployeeViewModel(getEmployeeUseCase, startChatUseCase, router)

    @Test
    fun `state is pending until the employee is loaded`() = runTest {
        assertTrue(viewModel.stateFlow.value is Container.Pending)
    }

    @Test
    fun `loads the employee card`() = runTest {
        coEvery { getEmployeeUseCase("7") } returns employee

        viewModel.load("7")

        assertEquals(employee, (viewModel.stateFlow.value as Container.Success).value)
    }

    @Test
    fun `failed load turns into an error state`() = runTest {
        val error = DirectoryUnavailableException()
        coEvery { getEmployeeUseCase("7") } throws error

        viewModel.load("7")

        assertSame(error, (viewModel.stateFlow.value as Container.Error).exception)
    }

    @Test
    fun `loading the same id again does not repeat the request`() = runTest {
        coEvery { getEmployeeUseCase(any()) } returns employee

        viewModel.load("7")
        viewModel.load("7")
        viewModel.load("8")

        coVerify(exactly = 1) { getEmployeeUseCase("7") }
        coVerify(exactly = 1) { getEmployeeUseCase("8") }
    }

    @Test
    fun `start chat opens the created room with the employee name`() = runTest {
        coEvery { startChatUseCase(Id("@olha:localhost")) } returns Id("!room:localhost")

        viewModel.startChat(Id("@olha:localhost"), "Olha Oleshchuk")

        verify(exactly = 1) { router.openChat("!room:localhost", "Olha Oleshchuk") }
        assertFalse(viewModel.isStartingChat.value)
    }

    @Test
    fun `second tap while the chat is being created is ignored`() = runTest {
        val gate = CompletableDeferred<Id>()
        coEvery { startChatUseCase(any()) } coAnswers { gate.await() }

        viewModel.startChat(Id("@olha:localhost"), "Olha")
        assertTrue(viewModel.isStartingChat.value)
        viewModel.startChat(Id("@olha:localhost"), "Olha")
        gate.complete(Id("!room:localhost"))

        coVerify(exactly = 1) { startChatUseCase(any()) }
        assertFalse(viewModel.isStartingChat.value)
    }

    @Test
    fun `failed chat start is reported and the button is released`() = runTest {
        val error = IllegalStateException("Matrix is down")
        coEvery { startChatUseCase(any()) } throws error

        viewModel.startChat(Id("@olha:localhost"), "Olha")

        verify(exactly = 1) { exceptionHandler.handleException(error) }
        verify(exactly = 0) { router.openChat(any(), any()) }
        assertFalse(viewModel.isStartingChat.value)
    }
}
