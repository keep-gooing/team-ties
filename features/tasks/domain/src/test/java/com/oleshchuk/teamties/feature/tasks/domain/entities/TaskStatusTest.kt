package com.oleshchuk.teamties.feature.tasks.domain.entities

import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus.Category
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskStatusTest {

    @Test
    fun `maps known status names to categories case-insensitively`() {
        assertEquals(Category.TODO, TaskStatus("To Do").category)
        assertEquals(Category.TODO, TaskStatus("BACKLOG").category)
        assertEquals(Category.IN_PROGRESS, TaskStatus("In Progress").category)
        assertEquals(Category.IN_PROGRESS, TaskStatus("in review").category)
        assertEquals(Category.DONE, TaskStatus("Done").category)
        assertEquals(Category.DONE, TaskStatus("Resolved").category)
    }

    @Test
    fun `maps unknown or blank status to UNKNOWN`() {
        assertEquals(Category.UNKNOWN, TaskStatus("Something Custom").category)
        assertEquals(Category.UNKNOWN, TaskStatus("").category)
    }

    @Test
    fun `preserves the original status name`() {
        assertEquals("In Review", TaskStatus("In Review").name)
    }
}

class TaskStatusFlowTest {

    @Test
    fun `next status walks to do, in progress, done`() {
        assertEquals("In Progress", TaskStatus("Backlog").nextStatusName)
        assertEquals("Done", TaskStatus("In Review").nextStatusName)
        assertEquals(null, TaskStatus("Done").nextStatusName)
        assertEquals(null, TaskStatus("Custom").nextStatusName)
    }
}
