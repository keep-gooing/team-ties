package com.oleshchuk.teamties.feature.tasks.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TaskTest {

    private val today = LocalDate.of(2026, 10, 15)

    private fun task(status: String, due: LocalDate?) =
        Task.Default(Id("1"), "PROJ-1", "T", TaskStatus(status), dueDate = due)

    @Test
    fun `open task past its due date is overdue`() {
        assertTrue(task("To Do", today.minusDays(1)).isOverdue(today))
    }

    @Test
    fun `due today, done or without date is not overdue`() {
        assertFalse(task("To Do", today).isOverdue(today))
        assertFalse(task("Done", today.minusDays(3)).isOverdue(today))
        assertFalse(task("To Do", null).isOverdue(today))
    }

    @Test
    fun `priority parses Jira names case-insensitively`() {
        assertEquals(TaskPriority.HIGH, TaskPriority.fromName("high"))
        assertEquals(TaskPriority.LOWEST, TaskPriority.fromName(" Lowest "))
        assertNull(TaskPriority.fromName("P1"))
        assertNull(TaskPriority.fromName(null))
    }
}
