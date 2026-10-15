package com.oleshchuk.teamties.feature.tasks.domain.drafts

import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TaskDraftParserTest {

    private val parser = TaskDraftParser()
    private val today = LocalDate.of(2026, 10, 15)

    @Test
    fun `plain text is left untouched`() {
        val draft = parser.parse("Prepare the sprint demo", today)

        assertEquals("Prepare the sprint demo", draft.summary)
        assertNull(draft.priority)
        assertNull(draft.dueDate)
    }

    @Test
    fun `picks up english priority and relative date`() {
        val draft = parser.parse("Send the report tomorrow !high", today)

        assertEquals("Send the report", draft.summary)
        assertEquals(TaskPriority.HIGH, draft.priority)
        assertEquals(today.plusDays(1), draft.dueDate)
    }

    @Test
    fun `picks up ukrainian date and urgency`() {
        val draft = parser.parse("Надіслати звіт завтра терміново", today)

        assertEquals("Надіслати звіт", draft.summary)
        assertEquals(TaskPriority.HIGHEST, draft.priority)
        assertEquals(today.plusDays(1), draft.dueDate)
    }

    @Test
    fun `drops the preposition before a weekday`() {
        val draft = parser.parse("Call the client on Friday", today)

        assertEquals("Call the client", draft.summary)
        assertEquals(LocalDate.of(2026, 10, 16), draft.dueDate)
    }

    @Test
    fun `weekday that is today moves to next week`() {
        val thursday = LocalDate.of(2026, 10, 15)

        val draft = parser.parse("Retro thursday", thursday)

        assertEquals(thursday.plusDays(7), draft.dueDate)
    }

    @Test
    fun `understands in N days and next week`() {
        assertEquals(today.plusDays(3), parser.parse("Review PR in 3 days", today).dueDate)
        assertEquals(today.plusDays(3), parser.parse("Перевірити PR через 3 дні", today).dueDate)
        assertEquals(today.plusWeeks(1), parser.parse("Plan release next week", today).dueDate)
    }

    @Test
    fun `understands numeric dates and rolls past ones to next year`() {
        assertEquals(LocalDate.of(2026, 10, 20), parser.parse("Deploy 20.10", today).dueDate)
        assertEquals(LocalDate.of(2027, 3, 5), parser.parse("Deploy 05.03", today).dueDate)
        assertEquals(LocalDate.of(2026, 11, 2), parser.parse("Deploy 2026-11-02", today).dueDate)
    }

    @Test
    fun `text made only of markers keeps the original text as summary`() {
        val draft = parser.parse("tomorrow", today)

        assertEquals("tomorrow", draft.summary)
        assertEquals(today.plusDays(1), draft.dueDate)
    }

    @Test
    fun `first marker of each kind wins`() {
        val draft = parser.parse("Fix !low bug !high today tomorrow", today)

        assertEquals(TaskPriority.LOW, draft.priority)
        assertEquals(today, draft.dueDate)
    }

    @Test
    fun `message draft uses first sentence and quotes the full message`() {
        val text = "Please fix the login bug tomorrow. It crashes on the sign-in screen when the password has a plus."

        val draft = parser.fromMessage(text, "alice", today)

        assertEquals("Please fix the login bug", draft.summary)
        assertEquals(today.plusDays(1), draft.dueDate)
        assertEquals("alice: «$text»", draft.description)
    }

    @Test
    fun `long message without punctuation is cut on a word boundary`() {
        val text = "word ".repeat(40).trim()

        val draft = parser.fromMessage(text, "bob", today)

        assert(draft.summary.length <= 81)
        assert(draft.summary.endsWith("…"))
    }

    @Test
    fun `removing a date does not leave a dangling separator`() {
        assertEquals("T3 test: alice to bob", parser.parse("T3 test: alice to bob, 2026-10-15", today).summary)
        assertEquals("Fix the login bug", parser.parse("Fix the login bug — tomorrow", today).summary)
        assertEquals("Ping the team:", parser.parse("Ping the team:", today).summary)
    }

    @Test
    fun `message draft with a trailing date has a clean summary`() {
        val draft = parser.fromMessage("T3 test: alice to bob, 2026-10-15", "alice", today)

        assertEquals("T3 test: alice to bob", draft.summary)
        assertEquals(today, draft.dueDate)
    }
}
