package com.oleshchuk.teamties.feature.directory.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetEmployeeUseCaseTest {

    private val repository = mockk<DirectoryRepository>()
    private val useCase = GetEmployeeUseCaseImpl(repository)

    @Test
    fun `delegates employee lookup to repository`() = runTest {
        val employee = Employee.Default(Id("1"), "Alice", "Eng", "Dev", messengerUserId = Id("@alice:localhost"))
        coEvery { repository.getEmployee("1") } returns employee

        assertEquals(employee, useCase.invoke("1"))
    }
}
