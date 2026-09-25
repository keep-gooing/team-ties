package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.exceptions.EmptyTaskSummaryException
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Test
import java.time.LocalDate

class CreateTaskUseCaseTest {

    private val repository = mockk<TasksRepository>()
    private val useCase = CreateTaskUseCaseImpl(repository)
    private val created = TaskCreation(Task.Default(Id("1"), "PROJ-1", "Summary", TaskStatus("To Do")))

    @Test
    fun `delegates trimmed task to repository`() = runTest {
        val due = LocalDate.of(2026, 10, 20)
        coEvery { repository.createTask(any()) } returns created

        val result = useCase(
            NewTask(
                summary = "  Summary ",
                description = " desc ",
                priority = TaskPriority.HIGH,
                dueDate = due,
            )
        )

        assertSame(created, result)
        coVerify(exactly = 1) {
            repository.createTask(NewTask("Summary", "desc", TaskPriority.HIGH, due))
        }
    }

    @Test
    fun `drops blank description`() = runTest {
        coEvery { repository.createTask(any()) } returns created

        useCase(NewTask(summary = "Summary", description = "   "))

        coVerify(exactly = 1) { repository.createTask(NewTask("Summary", description = null)) }
    }

    @Test
    fun `chat overload links the task to the room`() = runTest {
        coEvery { repository.createTask(any()) } returns created

        useCase(chatId = Id("!room"), summary = "Summary", description = "desc")

        coVerify(exactly = 1) {
            repository.createTask(NewTask("Summary", "desc", chatId = Id("!room")))
        }
    }

    @Test
    fun `summary over the Jira limit is shortened and the full text moves to the description`() = runTest {
        coEvery { repository.createTask(any()) } returns created
        val long = "word ".repeat(80).trim()

        useCase(NewTask(summary = long, description = "extra"))

        coVerify(exactly = 1) {
            repository.createTask(
                match {
                    it.summary.length <= 255 && it.summary.endsWith("…") &&
                        it.description == "$long\n\nextra"
                }
            )
        }
    }

    @Test(expected = EmptyTaskSummaryException::class)
    fun `blank summary is rejected without calling Jira`() = runTest {
        useCase(NewTask(summary = "   "))
    }
}
