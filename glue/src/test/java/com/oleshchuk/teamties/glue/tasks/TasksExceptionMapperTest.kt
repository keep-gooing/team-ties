package com.oleshchuk.teamties.glue.tasks

import com.oleshchuk.teamties.data.tasks.exceptions.TasksUnavailableDataException
import com.oleshchuk.teamties.feature.tasks.domain.exceptions.TasksUnavailableException
import com.oleshchuk.teamties.glue.tasks.mappers.mapTasksErrors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class TasksExceptionMapperTest {

    @Test
    fun `GIVEN data exception WHEN mapTasksErrors THEN throw domain exception`() {
        val dataException = TasksUnavailableDataException(serverError = "Jira is down")

        val result = runCatching { mapTasksErrors { throw dataException } }.exceptionOrNull()

        result as TasksUnavailableException
        assertEquals("Jira is down", result.serverError)
        assertSame(dataException, result.cause)
    }

    @Test
    fun `GIVEN other exception WHEN mapTasksErrors THEN rethrow it unchanged`() {
        val exception = IllegalStateException()

        val result = runCatching { mapTasksErrors { throw exception } }.exceptionOrNull()

        assertSame(exception, result)
    }

    @Test
    fun `GIVEN no exception WHEN mapTasksErrors THEN return block result`() {
        assertEquals(42, mapTasksErrors { 42 })
    }

}
