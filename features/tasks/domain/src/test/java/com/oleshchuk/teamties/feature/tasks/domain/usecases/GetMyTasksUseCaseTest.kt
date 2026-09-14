package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

class GetMyTasksUseCaseTest {

    @MockK
    private lateinit var tasksRepository: TasksRepository

    private lateinit var useCase: GetMyTasksUseCaseImpl

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = GetMyTasksUseCaseImpl(tasksRepository)
    }

    @Test
    fun `GIVEN tasks repository WHEN invoke THEN delegate flow from repository`() {
        val expectedFlow = mockk<ListContainerFlow<Task>>()
        every { tasksRepository.getMyTasks() } returns expectedFlow

        val flow = useCase.invoke()

        assertSame(expectedFlow, flow)
    }

}
