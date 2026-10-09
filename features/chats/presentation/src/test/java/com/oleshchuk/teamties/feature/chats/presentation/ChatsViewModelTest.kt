package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.core.flowtest.FlowTestScope
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.chats.domain.DeleteChatUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.RefreshChatsUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.presentation.effects.ChatsUserChoices
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import io.mockk.awaits
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.just
import io.mockk.runs
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatsViewModelTest : AbstractViewModelTest<ChatsViewModel>() {

    @MockK
    private lateinit var getChatsUseCase: GetChatsUseCase

    @RelaxedMockK
    private lateinit var deleteChatUseCase: DeleteChatUseCase

    @RelaxedMockK
    private lateinit var createTaskUseCase: CreateTaskUseCase

    @RelaxedMockK
    private lateinit var findSimilarTasksUseCase: FindSimilarTasksUseCase

    @RelaxedMockK
    private lateinit var refreshChatsUseCase: RefreshChatsUseCase

    @RelaxedMockK
    private lateinit var router: ChatsRouter

    @MockK
    private lateinit var userChoices: ChatsUserChoices

    private val chatsFlow = MutableStateFlow<Container<List<Chat>>>(successContainer(emptyList()))

    override fun createViewModel(): ChatsViewModel {
        every { getChatsUseCase.invoke() } returns chatsFlow
        coEvery { userChoices.confirmChatRemoval(any()) } returns true
        return ChatsViewModel(
            getChatsUseCase,
            deleteChatUseCase,
            createTaskUseCase,
            findSimilarTasksUseCase,
            TaskDraftParser(),
            refreshChatsUseCase,
            router,
            userChoices,
        )
    }

    @Test
    fun `GIVEN empty chats list WHEN view-model is created THEN initial state contains empty list`() = runFlowTest {
        val collector = startCollectingState()

        val lastState = collector.lastItem.unwrap()
        assertEquals(0, lastState.chats.size)
    }

    @Test
    fun `GIVEN multiple chats WHEN view-model is created THEN initial state contains all chats`() = runFlowTest {
        val expectedChats = listOf(
            createChat(id = Id(1L), title = "Chat 1"),
            createChat(id = Id(2L), title = "Chat 2"),
            createChat(id = Id(3L), title = "Chat 3"),
        )
        chatsFlow.value = successContainer(expectedChats)

        val collector = startCollectingState()

        val lastState = collector.lastItem.unwrap()
        assertEquals(expectedChats.size, lastState.chats.size)
        assertEquals("Chat 1", lastState.chats[0].title)
        assertEquals("Chat 2", lastState.chats[1].title)
        assertEquals("Chat 3", lastState.chats[2].title)
    }

    @Test
    fun `GIVEN chats list WHEN view-model is created THEN all chats are enabled by default`() = runFlowTest {
        val expectedChats = listOf(
            createChat(id = Id(1L), title = "Chat 1"),
            createChat(id = Id(2L), title = "Chat 2"),
        )
        chatsFlow.value = successContainer(expectedChats)

        val collector = startCollectingState()

        val lastState = collector.lastItem.unwrap()
        assertTrue(lastState.chats[0].isEnabled)
        assertTrue(lastState.chats[1].isEnabled)
    }

    @Test
    fun `GIVEN valid chat id WHEN delete chat action is executed THEN chat is disabled`() = runFlowTest {
        val chatId = Id(1L)
        val expectedChats = listOf(
            createChat(id = chatId, title = "Chat 1"),
            createChat(id = Id(2L), title = "Chat 2"),
        )
        chatsFlow.value = successContainer(expectedChats)
        coEvery { deleteChatUseCase.invoke(chatId) } just awaits
        val collector = startCollectingState()

        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId, title = "Chat")))

        val lastState = collector.lastItem.unwrap()
        assertFalse(lastState.chats[0].isEnabled)
        assertTrue(lastState.chats[1].isEnabled)
    }

    @Test
    fun `GIVEN valid chat id and successful deletion WHEN delete chat action is executed THEN invoke delete use case`() = runFlowTest {
        val chatId = Id(1L)
        val expectedChats = listOf(createChat(id = chatId, title = "Chat 1"))
        chatsFlow.value = successContainer(expectedChats)
        coEvery { deleteChatUseCase.invoke(chatId) } just runs

        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId, title = "Chat")))

        coVerify(exactly = 1) {
            deleteChatUseCase.invoke(chatId)
        }
    }

    @Test
    fun `GIVEN valid chat id and failed deletion WHEN delete chat action is executed THEN chat is re-enabled after failure`() = runFlowTest {
        val chatId = Id(1L)
        val expectedChats = listOf(
            createChat(id = chatId, title = "Chat 1"),
            createChat(id = Id(2L), title = "Chat 2"),
        )
        chatsFlow.value = successContainer(expectedChats)
        val expectedException = RuntimeException("Deletion failed")
        coEvery { deleteChatUseCase.invoke(chatId) } throws expectedException
        val collector = startCollectingState()

        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId, title = "Chat")))
        advanceUntilIdle()

        val lastState = collector.lastItem.unwrap()
        assertTrue(lastState.chats[0].isEnabled)
        assertTrue(lastState.chats[1].isEnabled)
    }

    @Test
    fun `GIVEN valid chat id and failed deletion WHEN delete chat action is executed THEN exception is handled`() = runFlowTest {
        val chatId = Id(1L)
        val expectedChats = listOf(createChat(id = chatId, title = "Chat 1"))
        chatsFlow.value = successContainer(expectedChats)
        val expectedException = RuntimeException("Deletion failed")
        coEvery { deleteChatUseCase.invoke(chatId) } throws expectedException

        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId, title = "Chat")))
        advanceUntilIdle()

        coVerify(exactly = 1) {
            exceptionHandler.handleException(refEq(expectedException))
        }
    }

    @Test
    fun `GIVEN multiple chats WHEN multiple delete actions are executed sequentially THEN all chats are deleted`() = runFlowTest {
        val chatId1 = Id(1L)
        val chatId2 = Id(2L)
        val chatId3 = Id(3L)
        val expectedChats = listOf(
            createChat(id = chatId1, title = "Chat 1"),
            createChat(id = chatId2, title = "Chat 2"),
            createChat(id = chatId3, title = "Chat 3"),
        )
        chatsFlow.value = successContainer(expectedChats)
        coEvery { deleteChatUseCase.invoke(any()) } just awaits

        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId1, title = "Chat")))
        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId2, title = "Chat")))
        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId3, title = "Chat")))
        advanceUntilIdle()

        coVerify(exactly = 1) {
            deleteChatUseCase.invoke(chatId1)
        }
        coVerify(exactly = 1) {
            deleteChatUseCase.invoke(chatId2)
        }
        coVerify(exactly = 1) {
            deleteChatUseCase.invoke(chatId3)
        }
    }

    @Test
    fun `GIVEN multiple chats WHEN multiple delete actions are executed concurrently THEN all chats are disabled during deletion`() = runFlowTest {
        val chatId1 = Id(1L)
        val chatId2 = Id(2L)
        val expectedChats = listOf(
            createChat(id = chatId1, title = "Chat 1"),
            createChat(id = chatId2, title = "Chat 2"),
            createChat(id = Id(3L), title = "Chat 3"),
        )
        chatsFlow.value = successContainer(expectedChats)
        coEvery { deleteChatUseCase.invoke(any()) } just awaits
        val collector = startCollectingState()

        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId1, title = "Chat")))
        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId2, title = "Chat")))

        val lastState = collector.lastItem.unwrap()
        assertFalse(lastState.chats[0].isEnabled)
        assertFalse(lastState.chats[1].isEnabled)
        assertTrue(lastState.chats[2].isEnabled)
    }

    @Test
    fun `GIVEN valid chat id WHEN delete chat action is executed THEN only target chat is disabled`() = runFlowTest {
        val chatId = Id(2L)
        val expectedChats = listOf(
            createChat(id = Id(1L), title = "Chat 1"),
            createChat(id = chatId, title = "Chat 2"),
            createChat(id = Id(3L), title = "Chat 3"),
        )
        chatsFlow.value = successContainer(expectedChats)
        coEvery { deleteChatUseCase.invoke(chatId) } just awaits
        val collector = startCollectingState()

        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId, title = "Chat")))

        val lastState = collector.lastItem.unwrap()
        assertTrue(lastState.chats[0].isEnabled)
        assertFalse(lastState.chats[1].isEnabled)
        assertTrue(lastState.chats[2].isEnabled)
    }

    @Test
    fun `GIVEN chats flow emits updates WHEN new chats are added THEN state is updated with new chats`() = runFlowTest {
        val initialChats = listOf(createChat(id = Id(1L), title = "Chat 1"))
        chatsFlow.value = successContainer(initialChats)
        val collector = startCollectingState()

        val updatedChats = listOf(
            createChat(id = Id(1L), title = "Chat 1"),
            createChat(id = Id(2L), title = "Chat 2"),
        )
        chatsFlow.value = successContainer(updatedChats)

        val lastState = collector.lastItem.unwrap()
        assertEquals(2, lastState.chats.size)
    }

    @Test
    fun `GIVEN disabled chat WHEN chats flow emits updates THEN disabled state is preserved`() = runFlowTest {
        val chatId = Id(1L)
        val initialChats = listOf(createChat(id = chatId, title = "Chat 1"))
        chatsFlow.value = successContainer(initialChats)
        coEvery { deleteChatUseCase.invoke(chatId) } just awaits
        val collector = startCollectingState()

        viewModel.executeAction(ChatsAction.DeleteChat(createChat(id = chatId, title = "Chat")))

        val updatedChats = listOf(
            createChat(id = chatId, title = "Chat 1 Updated"),
        )
        chatsFlow.value = successContainer(updatedChats)

        val lastState = collector.lastItem.unwrap()
        assertFalse(lastState.chats[0].isEnabled)
    }

    @Test
    fun `GIVEN rejected removal WHEN delete chat action is executed THEN chat is not deleted`() = runFlowTest {
        val chat = createChat(id = Id(1L), title = "Chat 1")
        chatsFlow.value = successContainer(listOf(chat))
        coEvery { userChoices.confirmChatRemoval(chat) } returns false
        val collector = startCollectingState()

        viewModel.executeAction(ChatsAction.DeleteChat(chat))
        advanceUntilIdle()

        coVerify(exactly = 0) { deleteChatUseCase.invoke(any()) }
        assertTrue(collector.lastItem.unwrap().chats[0].isEnabled)
    }

    @Test
    fun `GIVEN chat WHEN delete chat action is executed THEN ask user for confirmation`() = runFlowTest {
        val chat = createChat(id = Id(1L), title = "Chat 1")
        chatsFlow.value = successContainer(listOf(chat))

        viewModel.executeAction(ChatsAction.DeleteChat(chat))
        advanceUntilIdle()

        coVerify(exactly = 1) { userChoices.confirmChatRemoval(chat) }
    }

    private fun FlowTestScope.startCollectingState() = viewModel.stateFlow.startCollecting()

    @Test
    fun `GIVEN chats with unread WHEN unread filter is toggled THEN only unread chats are listed`() = runFlowTest {
        chatsFlow.value = successContainer(
            listOf(
                createChat(id = Id(1L), title = "Read"),
                createChat(id = Id(2L), title = "Unread", unreadMessageCount = 3),
            )
        )
        val collector = startCollectingState()

        viewModel.executeAction(ChatsAction.ToggleUnreadFilter)

        val filtered = collector.lastItem.unwrap()
        assertEquals(listOf("Unread"), filtered.chats.map { it.title })
        assertEquals(1, filtered.unreadChatCount)
        assertTrue(filtered.hasChats)

        viewModel.executeAction(ChatsAction.ToggleUnreadFilter)

        assertEquals(2, collector.lastItem.unwrap().chats.size)
    }

    private fun createChat(
        id: Id,
        title: String,
        imageSource: ImageSource = ImageSource.Empty,
        lastMessage: String? = null,
        unreadMessageCount: Int = 0,
    ) = Chat.Default(
        id = id,
        title = title,
        imageSource = imageSource,
        lastMessage = lastMessage,
        unreadMessageCount = unreadMessageCount,
    )

}
