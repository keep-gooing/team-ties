package com.oleshchuk.teamties.glue.directory

import com.oleshchuk.teamties.data.directory.entities.DataEmployee
import com.oleshchuk.teamties.glue.directory.mappers.toDomainEmployee
import org.junit.Assert.assertEquals
import org.junit.Test

class EmployeeMapperTest {

    @Test
    fun `maps DataEmployee to domain Employee`() {
        val data = DataEmployee(
            id = "1",
            name = "Alice",
            department = "Engineering",
            role = "Android Developer",
            email = "alice@corp.local",
            matrixUserId = "@alice:localhost",
        )

        val employee = data.toDomainEmployee()

        assertEquals("1", employee.id.value)
        assertEquals("Alice", employee.name)
        assertEquals("Engineering", employee.department)
        assertEquals("Android Developer", employee.role)
        assertEquals("alice@corp.local", employee.email)
        assertEquals("@alice:localhost", employee.messengerUserId.value)
    }
}
