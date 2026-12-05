package com.oleshchuk.teamties.feature.directory.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.errorContainer
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.directory.domain.GetDirectoryUseCase
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.domain.exceptions.DirectoryUnavailableException
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class DirectoryViewModelTest : AbstractViewModelTest<DirectoryViewModel>() {

    @MockK
    private lateinit var getDirectoryUseCase: GetDirectoryUseCase

    @RelaxedMockK
    private lateinit var router: DirectoryRouter

    private val directoryFlow = MutableStateFlow<Container<List<Employee>>>(
        successContainer(
            listOf(
                employee("1", "Olha Oleshchuk", "Mobile"),
                employee("2", "Bohdan Koval", "Backend"),
                employee("3", "Iryna Melnyk", "Mobile QA"),
            )
        )
    )

    override fun createViewModel(): DirectoryViewModel {
        every { getDirectoryUseCase.invoke() } returns directoryFlow
        return DirectoryViewModel(getDirectoryUseCase, router)
    }

    @Test
    fun `all employees are listed while the query is empty`() = runFlowTest {
        val state = viewModel.stateFlow.startCollecting().lastItem.unwrap()

        assertEquals("", state.query)
        assertEquals(listOf("1", "2", "3"), state.employees.map { it.id.value })
    }

    @Test
    fun `search matches the name ignoring case and surrounding spaces`() = runFlowTest {
        val collector = viewModel.stateFlow.startCollecting()

        viewModel.executeAction(DirectoryAction.Search("  koval "))

        val state = collector.lastItem.unwrap()
        assertEquals("  koval ", state.query)
        assertEquals(listOf("2"), state.employees.map { it.id.value })
    }

    @Test
    fun `search matches the department`() = runFlowTest {
        val collector = viewModel.stateFlow.startCollecting()

        viewModel.executeAction(DirectoryAction.Search("mobile"))

        assertEquals(listOf("1", "3"), collector.lastItem.unwrap().employees.map { it.id.value })
    }

    @Test
    fun `query without matches gives an empty list`() = runFlowTest {
        val collector = viewModel.stateFlow.startCollecting()

        viewModel.executeAction(DirectoryAction.Search("design"))

        assertTrue(collector.lastItem.unwrap().employees.isEmpty())
    }

    @Test
    fun `query is kept when the directory is refreshed`() = runFlowTest {
        val collector = viewModel.stateFlow.startCollecting()
        viewModel.executeAction(DirectoryAction.Search("mobile"))

        directoryFlow.value = successContainer(listOf(employee("4", "Taras Bondar", "Mobile")))

        val state = collector.lastItem.unwrap()
        assertEquals("mobile", state.query)
        assertEquals(listOf("4"), state.employees.map { it.id.value })
    }

    @Test
    fun `loading and error states of the directory are passed through`() = runFlowTest {
        val collector = viewModel.stateFlow.startCollecting()

        directoryFlow.value = pendingContainer()
        assertTrue(collector.lastItem is Container.Pending)

        val error = DirectoryUnavailableException()
        directoryFlow.value = errorContainer(error)
        assertSame(error, (collector.lastItem as Container.Error).exception)
    }

    @Test
    fun `opening an employee goes through the router`() = runFlowTest {
        viewModel.executeAction(DirectoryAction.OpenEmployee("2"))

        verify(exactly = 1) { router.openEmployee("2") }
    }

    private fun employee(id: String, name: String, department: String) = Employee.Default(
        id = Id(id),
        name = name,
        department = department,
        role = "Engineer",
        messengerUserId = Id("@$id:localhost"),
    )
}
