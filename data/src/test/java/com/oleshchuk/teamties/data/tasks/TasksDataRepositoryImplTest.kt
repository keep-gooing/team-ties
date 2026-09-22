package com.oleshchuk.teamties.data.tasks

import com.oleshchuk.teamties.data.tasks.exceptions.TasksUnavailableDataException
import com.oleshchuk.teamties.data.tasks.remote.TasksApi
import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.feature.tasks.domain.resources.TasksStringProvider
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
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

        val stringProviderStore = mockk<StringProviderStore>()

        try {
            repository.createTask("room", "summary", "desc")
        } catch (e: TasksUnavailableDataException) {
            assertEquals(httpException, e.cause)
            assertEquals("Jira project key is not configured", e.getLocalizedErrorMessage(stringProviderStore))
        }
    }

    @Test
    fun `GIVEN 500 error WHEN createTask THEN throw exception with default error`() = runTest {
        val response = Response.error<Any>(500, "".toResponseBody(null))
        val httpException = HttpException(response)
        
        coEvery { 
            tasksApi.createTask(any()) 
        } throws httpException

        val stringProviderStore = mockk<StringProviderStore>()
        val tasksStringProvider = mockk<TasksStringProvider>()
        every { tasksStringProvider.tasksUnavailableErrorMessage } returns "Default Error"
        every { stringProviderStore.invoke<TasksStringProvider>() } returns tasksStringProvider

        try {
            repository.createTask("room", "summary", "desc")
        } catch (e: TasksUnavailableDataException) {
            assertEquals(httpException, e.cause)
            assertEquals("Default Error", e.getLocalizedErrorMessage(stringProviderStore))
        }
    }
}
