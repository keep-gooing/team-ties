package com.oleshchuk.teamties.data.tasks

import com.oleshchuk.teamties.data.tasks.entities.DataNewTask
import com.oleshchuk.teamties.data.tasks.exceptions.TasksUnavailableDataException
import com.oleshchuk.teamties.data.tasks.remote.TasksApi
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class TasksDataRepositoryImplTest {

    private val tasksApi = mockk<TasksApi>()
    private val repository = TasksDataRepositoryImpl(tasksApi)

    @Test
    fun `GIVEN 400 error WHEN createTask THEN throw exception with server error`() = runTest {
        val json = """{"error": "Jira project key is not configured"}"""
        val response = Response.error<Any>(400, json.toResponseBody(null))
        val httpException = HttpException(response)

        coEvery {
            tasksApi.createTask(any())
        } throws httpException

        try {
            repository.createTask(DataNewTask(summary = "summary", description = "desc", roomId = "room"))
            fail("Expected TasksUnavailableDataException")
        } catch (e: TasksUnavailableDataException) {
            assertEquals(httpException, e.cause)
            assertEquals("Jira project key is not configured", e.serverError)
        }
    }

    @Test
    fun `GIVEN 500 error WHEN createTask THEN throw exception without server error`() = runTest {
        val response = Response.error<Any>(500, "".toResponseBody(null))
        val httpException = HttpException(response)

        coEvery {
            tasksApi.createTask(any())
        } throws httpException

        try {
            repository.createTask(DataNewTask(summary = "summary", description = "desc", roomId = "room"))
            fail("Expected TasksUnavailableDataException")
        } catch (e: TasksUnavailableDataException) {
            assertEquals(httpException, e.cause)
            assertNull(e.serverError)
        }
    }

    @Test
    fun `GIVEN cancellation WHEN getMyTasks THEN rethrow without wrapping`() = runTest {
        val cancellation = CancellationException("cancelled")
        coEvery { tasksApi.getMyTasks(any()) } throws cancellation

        try {
            repository.getMyTasks()
            fail("Expected CancellationException")
        } catch (e: TasksUnavailableDataException) {
            fail("Cancellation must not be wrapped")
        } catch (e: CancellationException) {
            assertSame(cancellation, e)
        }
    }

    @Test
    fun `GIVEN network failure WHEN getMyTasks THEN wrap into data exception`() = runTest {
        val ioException = IOException("offline")
        coEvery { tasksApi.getMyTasks(any()) } throws ioException

        try {
            repository.getMyTasks()
            fail("Expected TasksUnavailableDataException")
        } catch (e: TasksUnavailableDataException) {
            assertSame(ioException, e.cause)
            assertNull(e.serverError)
        }
    }
}
