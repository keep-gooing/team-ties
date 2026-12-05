package com.oleshchuk.teamties.feature.chats.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.chats.domain.GetChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetMessagesUseCase
import com.oleshchuk.teamties.feature.chats.domain.ResolveAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SaveChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendMessageUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

class ChatRoomScreenTest : AbstractComposableTest() {

    private val incoming = Message(Id("\$1"), "Alice", "Please fix the login bug", 1_700_000_000_000L, isMine = false)
    private val outgoing = Message(Id("\$2"), "me", "On it", 1_700_000_060_000L, isMine = true)
    private val file = Message(
        Id("\$3"), "Alice", "", 1_700_000_120_000L, isMine = false,
        attachment = Attachment(Attachment.Kind.File, "mxc://file", "spec.pdf", "application/pdf", 4096),
    )

    private val getMessages = mockk<GetMessagesUseCase>()
    private val sendMessage = mockk<SendMessageUseCase>(relaxed = true)
    private val sendAttachment = mockk<SendAttachmentUseCase>(relaxed = true)
    private val resolveAttachment = mockk<ResolveAttachmentUseCase>()
    private val getAppearance = mockk<GetChatAppearanceUseCase>()
    private val saveAppearance = mockk<SaveChatAppearanceUseCase>(relaxed = true)
    private val createTask = mockk<CreateTaskUseCase>()
    private val findSimilar = mockk<FindSimilarTasksUseCase>(relaxed = true)
    private val router = mockk<ChatsRouter>(relaxed = true)

    private fun viewModel() = ChatRoomViewModel(
        getMessages,
        sendMessage,
        sendAttachment,
        resolveAttachment,
        getAppearance,
        saveAppearance,
        createTask,
        findSimilar,
        TaskDraftParser(),
        router,
    )

    private fun AbstractComposableTest.ComposeTestScope.showRoom(
        messages: List<Message>,
        viewModel: ChatRoomViewModel = viewModel(),
    ): ChatRoomViewModel {
        coEvery { getMessages(any()) } returns messages
        coEvery { getAppearance(any()) } returns ChatAppearance.Default
        val screen = setScreen(viewModel) { chatRoomScreen("!room", "Team") }
        assertEquals("Team", screen.title)
        return viewModel
    }

    @Test
    fun `GIVEN empty room WHEN opened THEN placeholder is shown and message can be sent`() = runTest {
        showRoom(emptyList())

        onNodeWithText("No messages yet. Say hello!").assertIsDisplayed()
        onNode(hasSetTextAction()).performTextInput("Hello")
        onNodeWithContentDescription("Send").performClick()

        coVerify { sendMessage(Id("!room"), "Hello", any()) }
    }

    @Test
    fun `GIVEN messages WHEN bubbles long pressed THEN menu offers copy and task creation`() = runTest {
        val viewModel = showRoom(listOf(incoming, outgoing, file))

        onNodeWithText("On it").performTouchInput { longClick() }
        onNodeWithText("Copy").performClick()
        onNodeWithText("Please fix the login bug").performTouchInput { longClick() }
        onNodeWithText("Move to tasks").performClick()

        assertEquals(incoming, viewModel.taskSource.value)
    }

    @Test
    fun `GIVEN failing send WHEN failed bubble used THEN retry and delete are offered`() = runTest {
        coEvery { sendMessage(any(), any(), any()) } throws IllegalStateException()
        showRoom(listOf(incoming))

        onNode(hasSetTextAction()).performTextInput("Broken")
        onNodeWithContentDescription("Send").performClick()
        onNodeWithText("Broken").performTouchInput { longClick() }
        onNodeWithText("Retry").performClick()
        onNodeWithText("Broken").performClick()
        onNodeWithText("Broken").performTouchInput { longClick() }
        onNodeWithText("Delete").performClick()

        coVerify(atLeast = 2) { sendMessage(any(), "Broken", any()) }
    }

    @Test
    fun `GIVEN file attachment WHEN tapped THEN it is resolved`() = runTest {
        coEvery { resolveAttachment(any()) } returns "content://downloads/spec.pdf"
        showRoom(listOf(file))

        onNodeWithText("spec.pdf").performClick()

        coVerify { resolveAttachment(file.attachment!!) }
    }

    @Test
    fun `GIVEN unavailable attachment WHEN tapped THEN nothing is opened`() = runTest {
        coEvery { resolveAttachment(any()) } throws IllegalStateException()
        showRoom(listOf(file))

        onNodeWithText("spec.pdf").performClick()

        verify(exactly = 0) { router.openTask(any()) }
    }

    @Test
    fun `GIVEN toolbar palette action WHEN clicked THEN appearance sheet opens and saves choice`() = runTest {
        coEvery { getMessages(any()) } returns listOf(incoming)
        coEvery { getAppearance(any()) } returns ChatAppearance.Default
        val viewModel = viewModel()
        val screen = setScreen(viewModel) { chatRoomScreen("!room", "Team") }

        screen.clickAction()
        onNodeWithText("Chat appearance").assertIsDisplayed()
        viewModel.updateAppearance(ChatAppearance("ocean", "ocean", "sky"))
        viewModel.hideAppearancePicker()

        coVerify { saveAppearance(Id("!room"), ChatAppearance("ocean", "ocean", "sky")) }
    }

    @Test
    fun `GIVEN task source WHEN task created THEN snackbar offers to open it`() = runTest {
        coEvery { createTask(any()) } returns TaskCreation(
            Task.Default(Id("1"), "PROJ-9", "Fix login", TaskStatus(TaskStatus.TO_DO)),
            warnings = TaskCreation.Warning.entries.toSet(),
        )
        val viewModel = showRoom(listOf(incoming))

        viewModel.startTaskFromMessage(incoming)
        onAllNodesWithText("Create task").onFirst().assertIsDisplayed()
        viewModel.createTask(TaskDraft(summary = "Fix login"))

        onNodeWithText("Created PROJ-9", substring = true).assertIsDisplayed()
        onNodeWithText("Open").performClick()
        verify { router.openTask("PROJ-9") }
    }

    @Test
    fun `GIVEN failing task creation WHEN created THEN failure snackbar is shown`() = runTest {
        coEvery { createTask(any()) } throws IllegalStateException()
        val viewModel = showRoom(listOf(incoming))

        viewModel.startTaskFromMessage(incoming)
        viewModel.createTask(TaskDraft(summary = "Fix login"))

        onNodeWithText("Could not create the task").assertIsDisplayed()
        viewModel.dismissTaskSheet()
    }

}
