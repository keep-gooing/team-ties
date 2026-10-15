package com.oleshchuk.teamties.glue.tasks

import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.data.tasks.entities.DataTaskDetails
import com.oleshchuk.teamties.data.tasks.entities.DataTaskTransition
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.glue.tasks.mappers.parseJiraTimestamp
import com.oleshchuk.teamties.glue.tasks.mappers.toDomainTask
import com.oleshchuk.teamties.glue.tasks.mappers.toDomainTaskDetails
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TaskMapperTest {

    @Test
    fun `maps DataTask to domain Task`() {
        val dataTask = DataTask(
            id = "10001",
            key = "PROJ-1",
            title = "Fix login bug",
            status = "In Progress",
            assignee = "Olha O",
            url = "https://acme.atlassian.net/browse/PROJ-1",
            updatedAt = "2026-10-16T10:00:00.000+0000",
        )

        val task = dataTask.toDomainTask()

        assertEquals("10001", task.id.value)
        assertEquals("PROJ-1", task.key)
        assertEquals("Fix login bug", task.title)
        assertEquals(TaskStatus("In Progress"), task.status)
        assertEquals(TaskStatus.Category.IN_PROGRESS, task.status.category)
        assertEquals("Olha O", task.assignee)
        assertEquals("https://acme.atlassian.net/browse/PROJ-1", task.url)
        assertEquals("2026-10-16T10:00:00.000+0000", task.updatedAt)
    }

    @Test
    fun `maps null assignee`() {
        val dataTask = DataTask("2", "PROJ-2", "T", "To Do", null, "", "")

        assertNull(dataTask.toDomainTask().assignee)
    }
}

class TaskDetailsMapperTest {

    @Test
    fun `maps priority, due date and Jira timestamps`() {
        val details = DataTaskDetails(
            task = DataTask("1", "PROJ-1", "T", "To Do", null, "", "", priority = "high", dueDate = "2026-10-20"),
            description = "Steps",
            reporter = "Olha",
            createdAt = "2026-10-14T09:00:00.000+0000",
            roomId = "!room",
            transitions = listOf(DataTaskTransition("21", "Start", "In Progress")),
            comments = emptyList(),
        ).toDomainTaskDetails()

        assertEquals(TaskPriority.HIGH, details.task.priority)
        assertEquals(LocalDate.of(2026, 10, 20), details.task.dueDate)
        assertEquals(1_791_968_400_000L, details.createdAtMillis)
        assertEquals(TaskStatus.Category.IN_PROGRESS, details.transitions.single().targetStatus.category)
        assertEquals("!room", details.chatId?.value)
    }

    @Test
    fun `bad timestamp and date fall back safely`() {
        assertEquals(0L, parseJiraTimestamp("yesterday"))
        assertNull(DataTask("1", "K", "T", "To Do", null, "", "", dueDate = "soon").toDomainTask().dueDate)
    }
}
