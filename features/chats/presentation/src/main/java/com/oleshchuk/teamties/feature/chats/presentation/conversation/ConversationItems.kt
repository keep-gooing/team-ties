package com.oleshchuk.teamties.feature.chats.presentation.conversation

import androidx.compose.runtime.Immutable
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import java.time.LocalDate

@Immutable
sealed class ConversationItem {

    abstract val key: String

    @Immutable
    data class DayHeader(val date: LocalDate) : ConversationItem() {
        override val key: String = "day-$date"
    }

    @Immutable
    data class Bubble(
        val message: Message,
        val status: Status,
        val isFirstInGroup: Boolean,
        val isLastInGroup: Boolean,
    ) : ConversationItem() {
        override val key: String = message.id.value
    }

    enum class Status {
        Sent,
        Sending,
        Failed,
    }

}

fun buildConversationItems(
    messages: List<Message>,
    pending: List<PendingMessage>,
    dayOf: (Long) -> LocalDate,
): List<ConversationItem> {
    val entries = messages.map { it to ConversationItem.Status.Sent } +
        pending.map { it.message to if (it.isFailed) ConversationItem.Status.Failed else ConversationItem.Status.Sending }
    val items = ArrayList<ConversationItem>(entries.size + 8)
    var currentDay: LocalDate? = null
    entries.forEachIndexed { index, (message, status) ->
        val day = dayOf(message.sentAt)
        if (day != currentDay) {
            items += ConversationItem.DayHeader(day)
            currentDay = day
        }
        val previous = entries.getOrNull(index - 1)?.first
        val next = entries.getOrNull(index + 1)?.first
        items += ConversationItem.Bubble(
            message = message,
            status = status,
            isFirstInGroup = previous == null || !isSameGroup(previous, message, dayOf),
            isLastInGroup = next == null || !isSameGroup(message, next, dayOf),
        )
    }
    return items
}

@Immutable
data class PendingMessage(
    val message: Message,
    val contentUri: String?,
    val isFailed: Boolean = false,
)

private fun isSameGroup(first: Message, second: Message, dayOf: (Long) -> LocalDate): Boolean {
    return first.isMine == second.isMine &&
        first.sender == second.sender &&
        second.sentAt - first.sentAt in 0..GROUP_WINDOW_MILLIS &&
        dayOf(first.sentAt) == dayOf(second.sentAt)
}

private const val GROUP_WINDOW_MILLIS = 5 * 60 * 1000L
