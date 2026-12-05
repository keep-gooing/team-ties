package com.oleshchuk.teamties.feature.tasks.presentation.resources

import com.oleshchuk.teamties.feature.tasks.domain.exceptions.TasksUnavailableException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TasksExceptionLocalizerTest {

    private val localizer = TasksExceptionLocalizer(
        object : TasksStringProvider {
            override val tasksUnavailableErrorMessage = "Tasks are unavailable"
        }
    )

    @Test
    fun `server error text is shown when the service provides one`() {
        assertEquals("Jira project key is not configured", localizer.localize(TasksUnavailableException("Jira project key is not configured")))
    }

    @Test
    fun `generic message is used when the service gave no details`() {
        assertEquals("Tasks are unavailable", localizer.localize(TasksUnavailableException()))
    }

    @Test
    fun `other exceptions are left to the next localizer`() {
        assertNull(localizer.localize(IllegalStateException()))
    }
}
