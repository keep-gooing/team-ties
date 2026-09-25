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
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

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
}
