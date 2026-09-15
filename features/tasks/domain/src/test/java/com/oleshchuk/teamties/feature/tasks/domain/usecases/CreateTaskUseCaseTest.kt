package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Test

class CreateTaskUseCaseTest {

    private val repository = mockk<TasksRepository>()
    private val useCase = CreateTaskUseCaseImpl(repository)

    @Test
    fun `delegates creation to repository`() = runTest {
        val expected = Task.Default(Id("1"), "PROJ-1", "Summary", TaskStatus("To Do"))
        coEvery { repository.createTask("!room", "Summary", "desc") } returns expected

        val result = useCase.invoke("!room", "Summary", "desc")

        assertSame(expected, result)
        coVerify(exactly = 1) { repository.createTask("!room", "Summary", "desc") }
    }
}
