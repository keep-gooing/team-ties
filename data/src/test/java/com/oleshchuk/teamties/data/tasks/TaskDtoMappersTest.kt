package com.oleshchuk.teamties.data.tasks

import com.oleshchuk.teamties.data.tasks.remote.dto.TaskResponseDto
import com.oleshchuk.teamties.data.tasks.remote.toDataTask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TaskDtoMappersTest {

    @Test
    fun `maps all fields from DTO to DataTask`() {
        val dto = TaskResponseDto(
            id = "10001",
            key = "PROJ-1",
            title = "Fix login bug",
            status = "In Progress",
            assignee = "Olha O",
            url = "https://acme.atlassian.net/browse/PROJ-1",
            updatedAt = "2026-06-16T10:00:00.000+0000",
        )

        val dataTask = dto.toDataTask()

        assertEquals("10001", dataTask.id)
        assertEquals("PROJ-1", dataTask.key)
        assertEquals("Fix login bug", dataTask.title)
        assertEquals("In Progress", dataTask.status)
        assertEquals("Olha O", dataTask.assignee)
        assertEquals("https://acme.atlassian.net/browse/PROJ-1", dataTask.url)
        assertEquals("2026-06-16T10:00:00.000+0000", dataTask.updatedAt)
    }

    @Test
    fun `keeps null assignee`() {
        val dto = TaskResponseDto(
            id = "2", key = "PROJ-2", title = "Unassigned",
            status = "To Do", assignee = null,
            url = "https://acme.atlassian.net/browse/PROJ-2", updatedAt = "",
        )

        assertNull(dto.toDataTask().assignee)
    }
}
