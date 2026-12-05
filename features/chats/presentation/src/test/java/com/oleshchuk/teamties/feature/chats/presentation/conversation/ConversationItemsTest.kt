package com.oleshchuk.teamties.feature.chats.presentation.conversation

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ConversationItemsTest {

    private val dayOf: (Long) -> LocalDate = { LocalDate.ofEpochDay(it / DAY) }

    @Test
    fun `GIVEN no messages WHEN building items THEN result is empty`() {
        assertTrue(buildConversationItems(emptyList(), emptyList(), dayOf).isEmpty())
    }

    @Test
    fun `GIVEN messages from one sender within window WHEN building items THEN they form one group under one header`() {
        val messages = listOf(
            message("1", sentAt = DAY + 0, sender = "Ann"),
            message("2", sentAt = DAY + MINUTE, sender = "Ann"),
            message("3", sentAt = DAY + 2 * MINUTE, sender = "Ann"),
        )

        val items = buildConversationItems(messages, emptyList(), dayOf)

        assertEquals(4, items.size)
        assertEquals(ConversationItem.DayHeader(LocalDate.ofEpochDay(1)), items[0])
        val bubbles = items.drop(1).map { it as ConversationItem.Bubble }
        assertEquals(listOf(true, false, false), bubbles.map { it.isFirstInGroup })
        assertEquals(listOf(false, false, true), bubbles.map { it.isLastInGroup })
        assertTrue(bubbles.all { it.status == ConversationItem.Status.Sent })
    }

    @Test
    fun `GIVEN messages split by sender gap and day WHEN building items THEN groups and headers break`() {
        val messages = listOf(
            message("1", sentAt = DAY, sender = "Ann"),
            message("2", sentAt = DAY + MINUTE, sender = "Bob"),
            message("3", sentAt = DAY + 20 * MINUTE, sender = "Bob"),
            message("4", sentAt = DAY + 21 * MINUTE, sender = "Me", isMine = true),
            message("5", sentAt = 2 * DAY + MINUTE, sender = "Me", isMine = true),
        )

        val items = buildConversationItems(messages, emptyList(), dayOf)

        assertEquals(
            listOf("day-1970-01-02", "1", "2", "3", "4", "day-1970-01-03", "5"),
            items.map { it.key },
        )
        val bubbles = items.filterIsInstance<ConversationItem.Bubble>()
        assertTrue(bubbles.all { it.isFirstInGroup && it.isLastInGroup })
    }

    @Test
    fun `GIVEN pending messages WHEN building items THEN they follow sent ones with their statuses`() {
        val sent = message("1", sentAt = DAY, sender = "Me", isMine = true)
        val sending = PendingMessage(message("2", sentAt = DAY + MINUTE, sender = "Me", isMine = true), contentUri = null)
        val failed = PendingMessage(
            message("3", sentAt = DAY + 2 * MINUTE, sender = "Me", isMine = true),
            contentUri = "content://x",
            isFailed = true,
        )

        val items = buildConversationItems(listOf(sent), listOf(sending, failed), dayOf)
            .filterIsInstance<ConversationItem.Bubble>()

        assertEquals(
            listOf(ConversationItem.Status.Sent, ConversationItem.Status.Sending, ConversationItem.Status.Failed),
            items.map { it.status },
        )
        assertTrue(items.first().isFirstInGroup)
        assertFalse(items[1].isFirstInGroup)
        assertTrue(items.last().isLastInGroup)
    }

    @Test
    fun `GIVEN out of order timestamps WHEN building items THEN messages are not grouped`() {
        val messages = listOf(
            message("1", sentAt = DAY + 2 * MINUTE, sender = "Ann"),
            message("2", sentAt = DAY + MINUTE, sender = "Ann"),
        )

        val bubbles = buildConversationItems(messages, emptyList(), dayOf)
            .filterIsInstance<ConversationItem.Bubble>()

        assertTrue(bubbles.all { it.isFirstInGroup && it.isLastInGroup })
    }

    @Test
    fun `GIVEN sizes WHEN formatting file size THEN uses matching unit`() {
        assertEquals("512 B", formatFileSize(512))
        assertEquals("%.1f KB".format(1.5), formatFileSize(1536))
        assertEquals("20 KB", formatFileSize(20 * 1024))
        assertEquals("%.1f MB".format(3.0), formatFileSize(3L * 1024 * 1024))
        assertEquals("%.1f GB".format(2.0), formatFileSize(2L * 1024 * 1024 * 1024))
        assertEquals("2048 GB", formatFileSize(2048L * 1024 * 1024 * 1024))
    }

    private fun message(
        id: String,
        sentAt: Long,
        sender: String,
        isMine: Boolean = false,
    ) = Message(
        id = Id(id),
        sender = sender,
        text = "text $id",
        sentAt = sentAt,
        isMine = isMine,
    )

    private companion object {
        const val MINUTE = 60_000L
        const val DAY = 24 * 60 * MINUTE
    }

}
