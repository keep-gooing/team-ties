package com.oleshchuk.teamties.feature.chats.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.presentation.ChatsViewModel.State
import io.mockk.mockk
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test

class ChatsScreenTest : AbstractComposableTest() {

    @Test
    fun `GIVEN initial state with multiple chats WHEN loaded THEN compare screenshots`() = runTest {
        val (state, onAction) = createStateAndAction()

        setContent {
            Box(Modifier.fillMaxSize()) {
                ChatsContent(state = state, onAction = onAction)
            }
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN empty state WHEN loaded THEN compare screenshots`() = runTest {
        val (state, onAction) = createStateAndAction(
            chats = persistentListOf()
        )

        setContent {
            Box(Modifier.fillMaxSize()) {
                ChatsContent(state = state, onAction = onAction)
            }
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN chats with unread messages WHEN loaded THEN compare screenshots`() = runTest {
        val (state, onAction) = createStateAndAction(
            chats = persistentListOf(
                Chat.Default(
                    id = Id(1),
                    title = "Alice Johnson",
                    lastMessage = "Hey, how are you doing?",
                    unreadMessageCount = 5,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(2),
                    title = "Bob Smith",
                    lastMessage = "Meeting at 3pm",
                    unreadMessageCount = 1,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(3),
                    title = "Charlie Brown",
                    lastMessage = "Thanks for the help!",
                    unreadMessageCount = 12,
                ).let { UiChat(it, isEnabled = true) },
            )
        )

        setContent {
            Box(Modifier.fillMaxSize()) {
                ChatsContent(state = state, onAction = onAction)
            }
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN mix of enabled and disabled chats WHEN loaded THEN compare screenshots`() = runTest {
        val (state, onAction) = createStateAndAction(
            chats = persistentListOf(
                Chat.Default(
                    id = Id(1),
                    title = "Enabled Chat",
                    lastMessage = "This chat is enabled",
                    unreadMessageCount = 2,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(2),
                    title = "Disabled Chat",
                    lastMessage = "This chat is disabled",
                    unreadMessageCount = 3,
                ).let { UiChat(it, isEnabled = false) },
                Chat.Default(
                    id = Id(3),
                    title = "Another Enabled Chat",
                    lastMessage = "Still working fine",
                    unreadMessageCount = 0,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(4),
                    title = "Another Disabled Chat",
                    lastMessage = "Cannot interact",
                    unreadMessageCount = 1,
                ).let { UiChat(it, isEnabled = false) },
            )
        )

        setContent {
            Box(Modifier.fillMaxSize()) {
                ChatsContent(state = state, onAction = onAction)
            }
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN chats with and without last messages WHEN loaded THEN compare screenshots`() = runTest {
        val (state, onAction) = createStateAndAction(
            chats = persistentListOf(
                Chat.Default(
                    id = Id(1),
                    title = "Chat with Message",
                    lastMessage = "This is the last message",
                    unreadMessageCount = 2,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(2),
                    title = "Chat without Message",
                    lastMessage = null,
                    unreadMessageCount = 0,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(3),
                    title = "Empty Chat",
                    lastMessage = null,
                    unreadMessageCount = 0,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(4),
                    title = "Chat with Long Message",
                    lastMessage = "This is a very long last message that should be truncated with ellipsis when displayed in the UI",
                    unreadMessageCount = 1,
                ).let { UiChat(it, isEnabled = true) },
            )
        )

        setContent {
            Box(Modifier.fillMaxSize()) {
                ChatsContent(state = state, onAction = onAction)
            }
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN single chat WHEN loaded THEN compare screenshots`() = runTest {
        val (state, onAction) = createStateAndAction(
            chats = persistentListOf(
                Chat.Default(
                    id = Id(1),
                    title = "Only Chat",
                    lastMessage = "Just one chat in the list",
                    unreadMessageCount = 7,
                ).let { UiChat(it, isEnabled = true) },
            )
        )

        setContent {
            Box(Modifier.fillMaxSize()) {
                ChatsContent(state = state, onAction = onAction)
            }
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN chat with high unread count WHEN loaded THEN compare screenshots`() = runTest {
        val (state, onAction) = createStateAndAction(
            chats = persistentListOf(
                Chat.Default(
                    id = Id(1),
                    title = "Very Active Chat",
                    lastMessage = "Last message from very active conversation",
                    unreadMessageCount = 99,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(2),
                    title = "Super Active Group",
                    lastMessage = "Group chat with many messages",
                    unreadMessageCount = 999,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(3),
                    title = "Normal Chat",
                    lastMessage = "Just a regular chat",
                    unreadMessageCount = 3,
                ).let { UiChat(it, isEnabled = true) },
            )
        )

        setContent {
            Box(Modifier.fillMaxSize()) {
                ChatsContent(state = state, onAction = onAction)
            }
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN chats with long titles WHEN loaded THEN compare screenshots`() = runTest {
        val (state, onAction) = createStateAndAction(
            chats = persistentListOf(
                Chat.Default(
                    id = Id(1),
                    title = "This is a very long chat title that should be truncated with ellipsis",
                    lastMessage = "Short message",
                    unreadMessageCount = 2,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(2),
                    title = "Normal Length Title",
                    lastMessage = "This is a very long last message that should also be truncated with ellipsis when displayed",
                    unreadMessageCount = 0,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(3),
                    title = "Another extremely long chat title that definitely needs truncation",
                    lastMessage = "Another very long message that will be cut off at some point",
                    unreadMessageCount = 5,
                ).let { UiChat(it, isEnabled = true) },
            )
        )

        setContent {
            Box(Modifier.fillMaxSize()) {
                ChatsContent(state = state, onAction = onAction)
            }
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN chats with various unread counts WHEN loaded THEN compare screenshots`() = runTest {
        val (state, onAction) = createStateAndAction(
            chats = persistentListOf(
                Chat.Default(
                    id = Id(1),
                    title = "Zero Unread",
                    lastMessage = "No unread messages",
                    unreadMessageCount = 0,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(2),
                    title = "Single Digit",
                    lastMessage = "Few messages",
                    unreadMessageCount = 7,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(3),
                    title = "Double Digit",
                    lastMessage = "Some messages",
                    unreadMessageCount = 42,
                ).let { UiChat(it, isEnabled = true) },
                Chat.Default(
                    id = Id(4),
                    title = "Triple Digit",
                    lastMessage = "Many messages",
                    unreadMessageCount = 123,
                ).let { UiChat(it, isEnabled = true) },
            )
        )

        setContent {
            Box(Modifier.fillMaxSize()) {
                ChatsContent(state = state, onAction = onAction)
            }
        }

        takeScreenshot()
    }

    private fun ComposeTestScope.createStateAndAction(
        chats: ImmutableList<UiChat> = createDefaultChats(),
    ): Pair<State, (ChatsAction) -> Unit> {
        val state = TestState(chats = chats)
        val onAction = mockk<(ChatsAction) -> Unit>(relaxed = true)
        return state to onAction
    }

    private fun createDefaultChats(): ImmutableList<UiChat> = persistentListOf(
        Chat.Default(
            id = Id(1),
            title = "John Doe",
            imageSource = ImageSource.Empty,
            lastMessage = "Hey! How are you?",
            unreadMessageCount = 3,
        ).let { UiChat(it, isEnabled = true) },
        Chat.Default(
            id = Id(2),
            title = "Jane Smith",
            imageSource = ImageSource.Empty,
            lastMessage = "See you tomorrow at the meeting",
            unreadMessageCount = 1,
        ).let { UiChat(it, isEnabled = false) },
        Chat.Default(
            id = Id(3),
            title = "Project Team",
            imageSource = ImageSource.Empty,
            lastMessage = "New task has been assigned",
            unreadMessageCount = 15,
        ).let { UiChat(it, isEnabled = true) },
        Chat.Default(
            id = Id(4),
            title = "Family Group",
            imageSource = ImageSource.Empty,
            lastMessage = null,
            unreadMessageCount = 0,
        ).let { UiChat(it, isEnabled = true) },
        Chat.Default(
            id = Id(5),
            title = "Support Chat",
            imageSource = ImageSource.Empty,
            lastMessage = "Your issue has been resolved",
            unreadMessageCount = 0,
        ).let { UiChat(it, isEnabled = true) },
    )

}
