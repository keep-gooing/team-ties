package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FindSimilarTasksUseCaseTest {

    private val repository = mockk<TasksRepository>()
    private val useCase = FindSimilarTasksUseCaseImpl(repository)

    @Test
    fun `waits for loaded tasks and returns similar ones`() = runTest {
        val login = Task.Default(Id("1"), "P-1", "Fix login bug on sign-in screen", TaskStatus("To Do"))
        every { repository.getMyTasks() } returns flowOf(pendingContainer(), successContainer(listOf(login)))

        val result = useCase("fix login bug")

        assertEquals(listOf("P-1"), result.map { it.key })
    }
}
