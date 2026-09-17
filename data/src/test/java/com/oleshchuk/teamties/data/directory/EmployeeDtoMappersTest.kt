package com.oleshchuk.teamties.data.directory

import com.oleshchuk.teamties.data.directory.remote.dto.EmployeeDto
import com.oleshchuk.teamties.data.directory.remote.toDataEmployee
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EmployeeDtoMappersTest {

    @Test
    fun `maps all fields from DTO to DataEmployee`() {
        val dto = EmployeeDto(
            id = "1",
            name = "Alice Anderson",
            department = "Engineering",
            role = "Android Developer",
            email = "alice@corp.local",
            matrixUserId = "@alice:localhost",
        )

        val data = dto.toDataEmployee()

        assertEquals("1", data.id)
        assertEquals("Alice Anderson", data.name)
        assertEquals("Engineering", data.department)
        assertEquals("Android Developer", data.role)
        assertEquals("alice@corp.local", data.email)
        assertEquals("@alice:localhost", data.matrixUserId)
    }

    @Test
    fun `keeps null email`() {
        val dto = EmployeeDto("2", "Bob", "Eng", "Dev", email = null, matrixUserId = "@bob:localhost")
        assertNull(dto.toDataEmployee().email)
    }
}
