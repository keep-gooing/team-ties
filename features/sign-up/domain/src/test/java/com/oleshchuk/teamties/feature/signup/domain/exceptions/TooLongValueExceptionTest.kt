package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TooLongValueExceptionTest {

    @Test
    fun `GIVEN TooLongValueException WHEN created THEN has correct inputField`() {
        val exception = TooLongValueException(InputField.Login, "a".repeat(20))

        assertEquals(InputField.Login, exception.inputField)
    }

    @Test
    fun `GIVEN TooLongValueException WHEN created THEN has correct value`() {
        val expectedValue = "a".repeat(20)

        val exception = TooLongValueException(InputField.Login, expectedValue)

        assertEquals(expectedValue, exception.value)
    }

    @Test
    fun `GIVEN TooLongValueException with Login field WHEN created THEN has correct message format including maxChars`() {
        val longValue = "a".repeat(20)
        val exception = TooLongValueException(InputField.Login, longValue)

        val message = exception.message

        assertTrue(message!!.contains("Login"))
        assertTrue(message.contains("too long"))
        assertTrue(message.contains("16"))
        assertTrue(message.contains("20"))
    }

    @Test
    fun `GIVEN TooLongValueException with Password field WHEN created THEN has correct message format including maxChars`() {
        val longValue = "a".repeat(30)
        val exception = TooLongValueException(InputField.Password, longValue)

        val message = exception.message

        assertTrue(message!!.contains("Password"))
        assertTrue(message.contains("too long"))
        assertTrue(message.contains("24"))
        assertTrue(message.contains("30"))
    }

    @Test
    fun `GIVEN TooLongValueException with FirstName WHEN created THEN has correct message with maxChars 32`() {
        val longValue = "a".repeat(35)
        val exception = TooLongValueException(InputField.FirstName, longValue)

        val message = exception.message

        assertTrue(message!!.contains("FirstName"))
        assertTrue(message.contains("32"))
        assertTrue(message.contains("35"))
    }

    @Test
    fun `GIVEN TooLongValueException with LastName WHEN created THEN has correct message with maxChars 32`() {
        val longValue = "a".repeat(40)
        val exception = TooLongValueException(InputField.LastName, longValue)

        val message = exception.message

        assertTrue(message!!.contains("LastName"))
        assertTrue(message.contains("32"))
        assertTrue(message.contains("40"))
    }

    @Test
    fun `GIVEN TooLongValueException with RepeatPassword WHEN created THEN has correct message with maxChars 24`() {
        val longValue = "a".repeat(25)
        val exception = TooLongValueException(InputField.RepeatPassword, longValue)

        val message = exception.message

        assertTrue(message!!.contains("RepeatPassword"))
        assertTrue(message.contains("24"))
        assertTrue(message.contains("25"))
    }

    @Test
    fun `GIVEN TooLongValueException with different values WHEN created THEN stores correct value`() {
        val value1 = "a".repeat(20)
        val value2 = "b".repeat(30)
        val exception1 = TooLongValueException(InputField.Login, value1)
        val exception2 = TooLongValueException(InputField.Password, value2)

        assertEquals(value1, exception1.value)
        assertEquals(value2, exception2.value)
    }
}
