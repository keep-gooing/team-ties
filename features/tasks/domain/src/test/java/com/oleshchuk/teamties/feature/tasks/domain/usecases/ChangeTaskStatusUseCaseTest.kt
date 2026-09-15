package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ChangeTaskStatusUseCaseTest {

    private val repository = mockk<TasksRepository>()
    private val useCase = ChangeTaskStatusUseCaseImpl(repository)

    @Test
    fun `delegates status change to repository`() = runTest {
        val updated = Task.Default(Id("1"), "PROJ-1", "Summary", TaskStatus("Done"))
        coEvery { repository.changeStatus("PROJ-1", "Done") } returns updated

        val result = useCase.invoke("PROJ-1", "Done")

        assertEquals("Done", result.status.name)
        coVerify(exactly = 1) { repository.changeStatus("PROJ-1", "Done") }
    }
}
