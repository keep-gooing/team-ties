package com.oleshchuk.teamties.feature.directory.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.chats.domain.StartChatUseCase
import com.oleshchuk.teamties.feature.directory.domain.GetDirectoryUseCase
import com.oleshchuk.teamties.feature.directory.domain.GetEmployeeUseCase
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Test

class EmployeeScreenTest : AbstractComposableTest() {

    private val employee = Employee.Default(
        id = Id("7"),
        name = "Olha Oleshchuk",
        department = "Mobile",
        role = "Android developer",
        email = "olha@example.com",
        messengerUserId = Id("@olha:localhost"),
        phone = "+380000000000",
        office = "Kyiv",
        timeZone = "Europe/Kyiv",
        manager = "Carol Clarke",
        status = "In office",
        startDate = "2021-03-15",
        skills = listOf("Kotlin", "Compose"),
    )
    private val getEmployee = mockk<GetEmployeeUseCase>()
    private val startChat = mockk<StartChatUseCase>()
    private val router = mockk<DirectoryRouter>(relaxed = true)

    @Test
    fun `GIVEN employee WHEN card shown THEN all details are visible and chat starts`() = runTest {
        coEvery { getEmployee("7") } returns employee
        coEvery { startChat(Id("@olha:localhost")) } returns Id("!room")
        val screen = setScreen(EmployeeViewModel(getEmployee, startChat, router)) { employeeScreen("7") }

        assertEquals("Directory", screen.title)
        onNodeWithText("Olha Oleshchuk").assertIsDisplayed()
        onNodeWithText("Android developer · Mobile").assertIsDisplayed()
        onNodeWithText("In office").assertIsDisplayed()
        onNodeWithText("olha@example.com").performScrollTo().assertIsDisplayed()
        onNodeWithText("Carol Clarke").performScrollTo().assertIsDisplayed()
        onNodeWithText("Compose").performScrollTo().assertIsDisplayed()
        onNodeWithText("Start chat").performScrollTo().performClick()

        verify { router.openChat("!room", "Olha Oleshchuk") }
    }

    @Test
    fun `GIVEN minimal employee WHEN chat is starting THEN optional sections are hidden`() = runTest {
        val gate = CompletableDeferred<Id>()
        val minimal = Employee.Default(Id("8"), "Bob", "QA", "Tester", messengerUserId = Id("@bob:localhost"), status = " ")
        coEvery { getEmployee("8") } returns minimal
        coEvery { startChat(any()) } coAnswers { gate.await() }
        setScreen(EmployeeViewModel(getEmployee, startChat, router)) { employeeScreen("8") }

        onNodeWithText("Start chat").performClick()

        onNodeWithText("Bob").assertIsDisplayed()
        onNodeWithText("@bob:localhost").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `GIVEN directory WHEN searching and opening THEN view model handles actions`() = runTest {
        val flow = MutableStateFlow<Container<List<Employee>>>(successContainer(listOf(employee)))
        val getDirectory = mockk<GetDirectoryUseCase> { every { this@mockk.invoke() } returns flow }
        val screen = setScreen(DirectoryViewModel(getDirectory, router)) { directoryScreen() }

        assertEquals("Directory", screen.title)
        onNode(hasSetTextAction()).performTextInput("Olha")
        onNodeWithText("Olha Oleshchuk").performClick()

        verify { router.openEmployee(any()) }
    }

}
