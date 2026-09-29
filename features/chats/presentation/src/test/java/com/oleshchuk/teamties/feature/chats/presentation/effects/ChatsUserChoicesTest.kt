package com.oleshchuk.teamties.feature.chats.presentation.effects

import com.oleshchuk.teamties.core.essentials.dialogs.DialogConfig
import com.oleshchuk.teamties.core.essentials.dialogs.Dialogs
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.presentation.resources.ChatsStringProvider
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChatsUserChoicesTest {

    @RelaxedMockK
    private lateinit var dialogs: Dialogs

    @MockK
    private lateinit var chatsStringProvider: ChatsStringProvider

    @MockK
    private lateinit var coreStringProvider: CoreStringProvider

    private lateinit var chatsUserChoices: ChatsUserChoicesImpl

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        chatsUserChoices = ChatsUserChoicesImpl(dialogs, chatsStringProvider, coreStringProvider)
    }

    @Test
    fun `GIVEN any chat WHEN confirmChatRemoval THEN show correct localized dialog`() = runTest {
        val expectedChat = mockk<Chat>()
        val expectedDialogConfig = prepareDialogForChat(expectedChat)

        chatsUserChoices.confirmChatRemoval(expectedChat)

        coVerify(exactly = 1) {
            dialogs.showAlertDialog(expectedDialogConfig)
        }
    }

    @Test
    fun `GIVEN any chat WHEN confirmChatRemoval THEN return user choice`() = runTest {
        val chat = mockk<Chat>()
        val dialogConfig = prepareDialogForChat(chat)
        coEvery { dialogs.showAlertDialog(dialogConfig) } returns true andThen false

        val confirmedResult = chatsUserChoices.confirmChatRemoval(chat)
        val cancelledResult = chatsUserChoices.confirmChatRemoval(chat)

        assertTrue(confirmedResult)
        assertFalse(cancelledResult)
    }

    private fun prepareDialogForChat(chat: Chat): DialogConfig {
        val expectedChatTitle = "Chat Title"
        every { chat.title } returns expectedChatTitle
        val config = DialogConfig.Default(
            title = "Delete",
            message = "Delete chat ${chat.title}",
            positiveButton = "Remove",
            negativeButton = "Cancel",
        )
        every { chatsStringProvider.confirmDeleteDialogTitle } returns config.title
        every { chatsStringProvider.confirmDeleteDialogMessage(refEq(chat)) } returns config.message
        every { coreStringProvider.deleteAction } returns config.positiveButton
        every { coreStringProvider.cancelAction } returns (config.negativeButton ?: "")
        return config
    }

}
