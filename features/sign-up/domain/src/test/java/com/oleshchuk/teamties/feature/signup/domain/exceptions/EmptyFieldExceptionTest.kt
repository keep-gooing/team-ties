package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EmptyFieldExceptionTest {

    @Test
    fun `GIVEN EmptyFieldException with Login field WHEN created THEN has correct inputField`() {
        val exception = EmptyFieldException(InputField.Login)

        assertEquals(InputField.Login, exception.inputField)
    }

    @Test
    fun `GIVEN EmptyFieldException with Password field WHEN created THEN has correct inputField`() {
        val exception = EmptyFieldException(InputField.Password)

        assertEquals(InputField.Password, exception.inputField)
    }

    @Test
    fun `GIVEN EmptyFieldException with FirstName field WHEN created THEN has correct message format`() {
        val exception = EmptyFieldException(InputField.FirstName)

        val message = exception.message

        assertTrue(message!!.contains("FirstName"))
        assertTrue(message.contains("empty"))
    }

    @Test
    fun `GIVEN EmptyFieldException with LastName field WHEN created THEN has correct message format`() {
        val exception = EmptyFieldException(InputField.LastName)

        val message = exception.message

        assertTrue(message!!.contains("LastName"))
        assertTrue(message.contains("empty"))
    }

}
