package com.oleshchuk.teamties.feature.chats.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.chats.domain.DeleteChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.RefreshChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.presentation.effects.ChatsUserChoices
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Test

class ChatsScreenScopeTest : AbstractComposableTest() {

    private val chats = MutableStateFlow<Container<List<Chat>>>(
        successContainer(listOf(Chat.Default(id = Id("!a"), title = "Alice", lastMessage = "Hi", unreadMessageCount = 1))),
    )
    private val getChats = mockk<GetChatsUseCase> { every { this@mockk.invoke() } returns chats }
    private val refresh = mockk<RefreshChatsUseCase>(relaxed = true)
    private val createTask = mockk<CreateTaskUseCase>()
    private val router = mockk<ChatsRouter>(relaxed = true)

    private fun viewModel() = ChatsViewModel(
        getChats,
        mockk<DeleteChatUseCase>(relaxed = true),
        createTask,
        mockk<FindSimilarTasksUseCase>(relaxed = true),
        TaskDraftParser(),
        refresh,
        router,
        mockk<ChatsUserChoices>(relaxed = true),
    )

    @Test
    fun `GIVEN chats screen WHEN toolbar actions and chat clicked THEN router navigates`() = runTest {
        val screen = setScreen(viewModel()) { chatsScreen() }

        assertEquals("Chats", screen.title)
        repeat(screen.actions.size) { screen.clickAction(it) }
        onNodeWithText("Alice").performClick()

        coVerify { refresh() }
        verify { router.launchSearch() }
        verify { router.launchTasks() }
        verify { router.launchDirectory() }
        verify { router.launchCalendar() }
        verify { router.openChat("!a", "Alice") }
    }

    @Test
    fun `GIVEN failing task creation WHEN created from chats THEN toast event is consumed`() = runTest {
        coEvery { createTask(any()) } throws IllegalStateException()
        val viewModel = viewModel()
        setScreen(viewModel) { chatsScreen() }

        viewModel.executeAction(ChatsAction.CreateTask(Id("!a"), TaskDraft(summary = "Fix")))

        onNodeWithText("Alice").assertIsDisplayed()
    }

}
