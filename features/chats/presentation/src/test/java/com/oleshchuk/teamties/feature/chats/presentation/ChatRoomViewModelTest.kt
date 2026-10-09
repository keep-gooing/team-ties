package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.chats.domain.GetChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetMessagesUseCase
import com.oleshchuk.teamties.feature.chats.domain.ResolveAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SaveChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendMessageUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.chats.presentation.tasks.TaskCreationEvent
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.async
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatRoomViewModelTest : AbstractViewModelTest<ChatRoomViewModel>() {

    @MockK
    private lateinit var getMessagesUseCase: GetMessagesUseCase

    @RelaxedMockK
    private lateinit var sendMessageUseCase: SendMessageUseCase

    @RelaxedMockK
    private lateinit var sendAttachmentUseCase: SendAttachmentUseCase

    @RelaxedMockK
    private lateinit var resolveAttachmentUseCase: ResolveAttachmentUseCase

    @MockK
    private lateinit var getChatAppearanceUseCase: GetChatAppearanceUseCase

    @RelaxedMockK
    private lateinit var saveChatAppearanceUseCase: SaveChatAppearanceUseCase

    @RelaxedMockK
    private lateinit var createTaskUseCase: CreateTaskUseCase

    @RelaxedMockK
    private lateinit var findSimilarTasksUseCase: FindSimilarTasksUseCase

    @RelaxedMockK
    private lateinit var router: ChatsRouter

    private val oceanAppearance = ChatAppearance(
        themeKey = "ocean",
        wallpaperKey = "ocean",
        bubbleColorKey = "sky",
    )

    private val created = TaskCreation(Task.Default(Id("1"), "PROJ-1", "Summary", TaskStatus("To Do")))

    private val message = Message(
        id = Id("\$event1"),
        sender = "alice",
        text = "Please fix the login bug",
        sentAt = 0L,
        isMine = false,
    )

    override fun createViewModel(): ChatRoomViewModel {
        coEvery { getMessagesUseCase(any()) } returns listOf(message)
        coEvery { getChatAppearanceUseCase(any()) } returns oceanAppearance
        return ChatRoomViewModel(
            getMessagesUseCase,
            sendMessageUseCase,
            sendAttachmentUseCase,
            resolveAttachmentUseCase,
            getChatAppearanceUseCase,
            saveChatAppearanceUseCase,
            createTaskUseCase,
            findSimilarTasksUseCase,
            TaskDraftParser(),
            router,
        )
    }

    @Test
    fun `GIVEN loaded room WHEN load THEN state contains messages`() = runTest {
        viewModel.load("!room:localhost")

        val state = viewModel.stateFlow.value
        assertTrue(state is Container.Success)
        assertEquals(listOf(message), (state as Container.Success).value)
    }

    @Test
    fun `GIVEN loaded room WHEN create task from draft THEN use case receives room id and draft fields`() = runTest {
        coEvery { createTaskUseCase(any<NewTask>()) } returns created
        viewModel.load("!room:localhost")

        viewModel.createTask(TaskDraft(summary = "Fix the login bug", description = "alice: «Fix»"))

        coVerify(exactly = 1) {
            createTaskUseCase(NewTask("Fix the login bug", "alice: «Fix»", chatId = Id("!room:localhost")))
        }
    }

    @Test
    fun `GIVEN blank summary WHEN create task THEN use case is not called`() = runTest {
        viewModel.load("!room:localhost")

        viewModel.createTask(TaskDraft(summary = "   "))

        coVerify(exactly = 0) { createTaskUseCase(any<NewTask>()) }
    }

    @Test
    fun `GIVEN room not loaded WHEN create task THEN use case is not called`() = runTest {
        viewModel.createTask(TaskDraft(summary = "Summary"))

        coVerify(exactly = 0) { createTaskUseCase(any<NewTask>()) }
    }

    @Test
    fun `GIVEN creation in flight WHEN create task twice THEN only one task is created`() = runTest {
        val gate = CompletableDeferred<Unit>()
        coEvery { createTaskUseCase(any<NewTask>()) } coAnswers {
            gate.await()
            created
        }
        viewModel.load("!room:localhost")

        viewModel.createTask(TaskDraft(summary = "Summary"))
        viewModel.createTask(TaskDraft(summary = "Summary"))
        gate.complete(Unit)
        advanceUntilIdle()

        coVerify(exactly = 1) { createTaskUseCase(any<NewTask>()) }
    }

    @Test
    fun `GIVEN failing use case WHEN create task THEN failure event is emitted and chat stays loaded`() = runTest {
        coEvery { createTaskUseCase(any<NewTask>()) } throws IllegalStateException("boom")
        viewModel.load("!room:localhost")
        val event = async { viewModel.taskEvents.first() }
        runCurrent()

        viewModel.createTask(TaskDraft(summary = "Summary"))
        advanceUntilIdle()

        assertEquals(TaskCreationEvent.Failed, event.await())
        assertTrue(viewModel.stateFlow.value is Container.Success)
    }

    @Test
    fun `GIVEN sent message WHEN start task from message THEN sheet opens with it`() = runTest {
        viewModel.startTaskFromMessage(message)

        assertEquals(message, viewModel.taskSource.value)
    }

    @Test
    fun `GIVEN pending local message WHEN start task from message THEN sheet stays closed`() = runTest {
        viewModel.startTaskFromMessage(message.copy(id = Id("local-1")))

        assertNull(viewModel.taskSource.value)
    }

    @Test
    fun `GIVEN chosen status and assignee WHEN create task THEN they are passed and sheet closes`() = runTest {
        coEvery { createTaskUseCase(any<NewTask>()) } returns created
        viewModel.load("!room:localhost")
        viewModel.startTaskFromMessage(message)

        viewModel.createTask(
            TaskDraft(summary = "Fix login", status = TaskStatus(TaskStatus.IN_PROGRESS), assignToMe = false)
        )
        advanceUntilIdle()

        coVerify(exactly = 1) {
            createTaskUseCase(
                NewTask(
                    summary = "Fix login",
                    chatId = Id("!room:localhost"),
                    status = TaskStatus(TaskStatus.IN_PROGRESS),
                    assignToMe = false,
                )
            )
        }
        assertNull(viewModel.taskSource.value)
        assertFalse(viewModel.isCreatingTask.value)
    }

    @Test
    fun `GIVEN failing use case WHEN create task from message THEN sheet stays open`() = runTest {
        coEvery { createTaskUseCase(any<NewTask>()) } throws IllegalStateException("boom")
        viewModel.load("!room:localhost")
        viewModel.startTaskFromMessage(message)

        viewModel.createTask(TaskDraft(summary = "Summary"))
        advanceUntilIdle()

        assertEquals(message, viewModel.taskSource.value)
        assertFalse(viewModel.isCreatingTask.value)
    }

    @Test
    fun `GIVEN attachment without text WHEN draft from message THEN attachment name becomes summary`() = runTest {
        val withFile = message.copy(
            text = "",
            attachment = Attachment(
                kind = Attachment.Kind.File,
                source = "mxc://file",
                name = "Specification.pdf",
                mimeType = null,
                sizeBytes = null,
            ),
        )

        val draft = viewModel.draftFromMessage(withFile)

        assertEquals("Specification.pdf", draft.summary)
    }

    @Test
    fun `WHEN open task THEN router opens task details`() = runTest {
        viewModel.openTask("PROJ-1")

        verify { router.openTask("PROJ-1") }
    }

    @Test
    fun `GIVEN saved appearance WHEN load THEN appearance is restored`() = runTest {
        viewModel.load("!room:localhost")

        assertEquals(oceanAppearance, viewModel.appearance.value)
    }

    @Test
    fun `GIVEN loaded room WHEN update appearance THEN it is saved for the room`() = runTest {
        viewModel.load("!room:localhost")
        val appearance = oceanAppearance.copy(bubbleColorKey = "rose")

        viewModel.updateAppearance(appearance)

        assertEquals(appearance, viewModel.appearance.value)
        coVerify(exactly = 1) { saveChatAppearanceUseCase(Id("!room:localhost"), appearance) }
    }

    @Test
    fun `GIVEN loaded room WHEN send text THEN message is sent trimmed and pending is cleared`() = runTest {
        viewModel.load("!room:localhost")

        viewModel.send("  hello  ")

        coVerify(exactly = 1) { sendMessageUseCase(Id("!room:localhost"), "hello", any()) }
        assertTrue(viewModel.pendingMessages.value.isEmpty())
    }

    @Test
    fun `GIVEN failing send WHEN send text THEN pending message is marked failed`() = runTest {
        coEvery { sendMessageUseCase(any(), any(), any()) } throws IllegalStateException()
        viewModel.load("!room:localhost")

        viewModel.send("hello")

        val pending = viewModel.pendingMessages.value.single()
        assertTrue(pending.isFailed)
        assertEquals("hello", pending.message.text)
    }
}
