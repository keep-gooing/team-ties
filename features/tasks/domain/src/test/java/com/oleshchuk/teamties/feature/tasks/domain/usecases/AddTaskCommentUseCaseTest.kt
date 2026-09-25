package com.oleshchuk.teamties.feature.tasks.domain.usecases

import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class AddTaskCommentUseCaseTest {

    private val repository = mockk<TasksRepository>()
    private val useCase = AddTaskCommentUseCaseImpl(repository)

    @Test
    fun `posts trimmed comment`() = runTest {
        val comment = TaskComment("1", "Olha", "On it", 0L)
        coEvery { repository.addComment("PROJ-1", "On it") } returns comment

        assertSame(comment, useCase("PROJ-1", "  On it "))
    }

    @Test
    fun `blank comment is ignored`() = runTest {
        assertNull(useCase("PROJ-1", "  "))
        coVerify(exactly = 0) { repository.addComment(any(), any()) }
    }
}
