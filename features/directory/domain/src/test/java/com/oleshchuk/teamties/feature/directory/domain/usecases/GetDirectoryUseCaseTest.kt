package com.oleshchuk.teamties.feature.directory.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertSame
import org.junit.Test

class GetDirectoryUseCaseTest {

    private val repository = mockk<DirectoryRepository>()
    private val useCase = GetDirectoryUseCaseImpl(repository)

    @Test
    fun `delegates flow from repository`() {
        val expected = mockk<ListContainerFlow<Employee>>()
        every { repository.getEmployees() } returns expected

        assertSame(expected, useCase.invoke())
    }
}
