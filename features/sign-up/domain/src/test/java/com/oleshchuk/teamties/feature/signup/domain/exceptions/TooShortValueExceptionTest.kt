package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TooShortValueExceptionTest {

    @Test
    fun `GIVEN TooShortValueException WHEN created THEN has correct inputField`() {
        val exception = TooShortValueException(InputField.Login, "abc")

        assertEquals(InputField.Login, exception.inputField)
    }

    @Test
    fun `GIVEN TooShortValueException WHEN created THEN has correct value`() {
        val expectedValue = "abc"

        val exception = TooShortValueException(InputField.Login, expectedValue)

        assertEquals(expectedValue, exception.value)
    }

    @Test
    fun `GIVEN TooShortValueException with Login field WHEN created THEN has correct message format including minChars`() {
        val exception = TooShortValueException(InputField.Login, "abc")

        val message = exception.message

        assertTrue(message!!.contains("Login"))
        assertTrue(message.contains("too short"))
        assertTrue(message.contains("4"))
        assertTrue(message.contains("3"))
    }

    @Test
    fun `GIVEN TooShortValueException with Password field WHEN created THEN has correct message format including minChars`() {
        val exception = TooShortValueException(InputField.Password, "pass1")

        val message = exception.message

        assertTrue(message!!.contains("Password"))
        assertTrue(message.contains("too short"))
        assertTrue(message.contains("6"))
        assertTrue(message.contains("5"))
    }

    @Test
    fun `GIVEN TooShortValueException with FirstName WHEN created THEN has correct message with minChars 2`() {
        val exception = TooShortValueException(InputField.FirstName, "J")

        val message = exception.message

        assertTrue(message!!.contains("FirstName"))
        assertTrue(message.contains("2"))
        assertTrue(message.contains("1"))
    }

    @Test
    fun `GIVEN TooShortValueException with LastName WHEN created THEN has correct message with minChars 4`() {
        val exception = TooShortValueException(InputField.LastName, "Doe")

        val message = exception.message

        assertTrue(message!!.contains("LastName"))
        assertTrue(message.contains("4"))
        assertTrue(message.contains("3"))
    }

    @Test
    fun `GIVEN TooShortValueException with different values WHEN created THEN stores correct value`() {
        val exception1 = TooShortValueException(InputField.Login, "a")
        val exception2 = TooShortValueException(InputField.Password, "12345")

        assertEquals("a", exception1.value)
        assertEquals("12345", exception2.value)
    }
}
