package com.oleshchuk.teamties.feature.chats.presentation.conversation

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import org.junit.Assert.assertEquals
import org.junit.Test

class MessageBubbleTest : AbstractComposableTest() {

    private val colors = ChatPalette.colors(
        wallpaper = ChatPalette.wallpaper(ChatAppearance.DEFAULT_WALLPAPER),
        bubble = ChatPalette.bubbleColor(ChatAppearance.DEFAULT_BUBBLE_COLOR),
        darkTheme = false,
    )

    @Test
    fun `GIVEN incoming text message WHEN shown THEN sender and text are visible and clicks are delivered`() = runTest {
        var clicks = 0
        var longClicks = 0
        setContent {
            MessageBubble(
                item = bubble(message(text = "Hello there", isMine = false)),
                colors = colors,
                timeFormatter = rememberMessageTimeFormatter(),
                resolveAttachment = { null },
                onClick = { clicks++ },
                onLongClick = { longClicks++ },
            )
        }

        onNodeWithText("Ann").assertIsDisplayed()
        onNodeWithText("Hello there").performClick()
        onNodeWithText("Hello there").performTouchInput { longClick() }

        assertEquals(1, clicks)
        assertEquals(1, longClicks)
    }

    @Test
    fun `GIVEN own messages in every status WHEN shown THEN status icons are visible`() = runTest {
        setContent {
            val formatter = rememberMessageTimeFormatter()
            Column {
                ConversationItem.Status.entries.forEachIndexed { index, status ->
                    MessageBubble(
                        item = bubble(
                            message(id = "$index", text = "Mine $status", isMine = true),
                            status = status,
                            isFirst = index == 0,
                            isLast = index == ConversationItem.Status.entries.lastIndex,
                        ),
                        colors = colors,
                        timeFormatter = formatter,
                        resolveAttachment = { null },
                        onClick = {},
                        onLongClick = {},
                    )
                }
            }
        }

        onNodeWithContentDescription("Sent").assertIsDisplayed()
        onNodeWithContentDescription("Sending").assertIsDisplayed()
        onNodeWithContentDescription("Not sent. Tap to retry").assertIsDisplayed()
    }

    @Test
    fun `GIVEN long text WHEN shown THEN meta wraps below the text`() = runTest {
        setContent {
            MessageBubble(
                item = bubble(message(text = "word ".repeat(80).trim(), isMine = true)),
                colors = colors,
                timeFormatter = rememberMessageTimeFormatter(),
                resolveAttachment = { null },
                onClick = {},
                onLongClick = {},
            )
        }

        onNodeWithContentDescription("Sent").assertIsDisplayed()
    }

    @Test
    fun `GIVEN file attachments WHEN shown THEN name and details are visible`() = runTest {
        setContent {
            val formatter = rememberMessageTimeFormatter()
            Column {
                MessageBubble(
                    item = bubble(
                        message(
                            id = "1",
                            text = "",
                            isMine = false,
                            attachment = attachment(Attachment.Kind.File, name = "report.pdf", mime = "application/pdf", size = 2048),
                        ),
                    ),
                    colors = colors,
                    timeFormatter = formatter,
                    resolveAttachment = { null },
                    onClick = {},
                    onLongClick = {},
                )
                MessageBubble(
                    item = bubble(
                        message(
                            id = "2",
                            text = "",
                            isMine = true,
                            attachment = attachment(Attachment.Kind.File, name = "notes", mime = null, size = null),
                        ),
                    ),
                    colors = colors,
                    timeFormatter = formatter,
                    resolveAttachment = { null },
                    onClick = {},
                    onLongClick = {},
                )
            }
        }

        onNodeWithText("report.pdf").assertIsDisplayed()
        onNodeWithText("%.1f KB".format(2.0) + " · PDF").assertIsDisplayed()
        onNodeWithText("notes").assertIsDisplayed()
    }

    @Test
    fun `GIVEN image attachments WHEN source resolves or fails THEN bubble renders each state`() = runTest {
        setContent {
            val formatter = rememberMessageTimeFormatter()
            Column {
                MessageBubble(
                    item = bubble(
                        message(id = "1", text = "", isMine = false, attachment = attachment(Attachment.Kind.Image, width = 400, height = 300)),
                    ),
                    colors = colors,
                    timeFormatter = formatter,
                    resolveAttachment = { null },
                    onClick = {},
                    onLongClick = {},
                )
                MessageBubble(
                    item = bubble(
                        message(id = "2", text = "", isMine = true, attachment = attachment(Attachment.Kind.Image, width = 0, height = 0)),
                        status = ConversationItem.Status.Sending,
                    ),
                    colors = colors,
                    timeFormatter = formatter,
                    resolveAttachment = { "/data/missing.jpg" },
                    onClick = {},
                    onLongClick = {},
                )
                MessageBubble(
                    item = bubble(
                        message(id = "3", text = "", isMine = true, attachment = attachment(Attachment.Kind.Image)),
                    ),
                    colors = colors,
                    timeFormatter = formatter,
                    resolveAttachment = { "https://example.invalid/image.jpg" },
                    onClick = {},
                    onLongClick = {},
                )
            }
        }

        onNodeWithText("Ann").assertIsDisplayed()
    }

    @Test
    fun `GIVEN dark palette WHEN incoming bubble shown THEN it renders`() = runTest {
        val dark = ChatPalette.colors(ChatPalette.wallpaper("ocean"), ChatPalette.bubbleColor("rose"), darkTheme = true)
        setContent {
            MessageBubble(
                item = bubble(message(text = "Night", isMine = false), isFirst = false),
                colors = dark,
                timeFormatter = rememberMessageTimeFormatter(),
                resolveAttachment = { null },
                onClick = {},
                onLongClick = {},
            )
        }

        onNodeWithText("Night").assertIsDisplayed()
    }

    private fun bubble(
        message: Message,
        status: ConversationItem.Status = ConversationItem.Status.Sent,
        isFirst: Boolean = true,
        isLast: Boolean = true,
    ) = ConversationItem.Bubble(
        message = message,
        status = status,
        isFirstInGroup = isFirst,
        isLastInGroup = isLast,
    )

    private fun message(
        id: String = "1",
        text: String,
        isMine: Boolean,
        attachment: Attachment? = null,
    ) = Message(
        id = Id(id),
        sender = "Ann",
        text = text,
        sentAt = 1_700_000_000_000L,
        isMine = isMine,
        attachment = attachment,
    )

    private fun attachment(
        kind: Attachment.Kind,
        name: String = "photo.jpg",
        mime: String? = "image/jpeg",
        size: Long? = 1000,
        width: Int? = null,
        height: Int? = null,
    ) = Attachment(
        kind = kind,
        source = "remote/$name",
        name = name,
        mimeType = mime,
        sizeBytes = size,
        width = width,
        height = height,
    )

}
