package com.oleshchuk.teamties.glue.tasks

import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.glue.tasks.mappers.toDomainTask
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
            updatedAt = "2026-06-16T10:00:00.000+0000",
        )

        val task = dataTask.toDomainTask()

        assertEquals("10001", task.id.value)
        assertEquals("PROJ-1", task.key)
        assertEquals("Fix login bug", task.title)
        assertEquals(TaskStatus("In Progress"), task.status)
        assertEquals(TaskStatus.Category.IN_PROGRESS, task.status.category)
        assertEquals("Olha O", task.assignee)
        assertEquals("https://acme.atlassian.net/browse/PROJ-1", task.url)
        assertEquals("2026-06-16T10:00:00.000+0000", task.updatedAt)
    }

    @Test
    fun `maps null assignee`() {
        val dataTask = DataTask("2", "PROJ-2", "T", "To Do", null, "", "")

        assertNull(dataTask.toDomainTask().assignee)
    }
}
