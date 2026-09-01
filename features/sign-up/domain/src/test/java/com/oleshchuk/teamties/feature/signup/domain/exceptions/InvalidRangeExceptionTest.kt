package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.verify
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InvalidRangeExceptionTest {

    @MockK
    private lateinit var stringProvider: SignUpStringProvider

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)
    }

    @Test
    fun `GIVEN InvalidRangeException WHEN created THEN has correct inputField`() {
        val exception = InvalidRangeException(InputField.Age, 15)

        assertEquals(InputField.Age, exception.inputField)
    }

    @Test
    fun `GIVEN InvalidRangeException WHEN created THEN has correct value`() {
        val expectedValue = 15

        val exception = InvalidRangeException(InputField.Age, expectedValue)

        assertEquals(expectedValue, exception.value)
    }

    @Test
    fun `GIVEN InvalidRangeException with Age field WHEN created THEN has correct message format including range`() {
        val exception = InvalidRangeException(InputField.Age, 15)

        val message = exception.message

        assertTrue(message!!.contains("Age"))
        assertTrue(message.contains("range"))
        assertTrue(message.contains("18"))
        assertTrue(message.contains("150"))
    }

    @Test
    fun `GIVEN InvalidRangeException with value below range WHEN created THEN has correct message`() {
        val exception = InvalidRangeException(InputField.Age, 10)

        val message = exception.message

        assertTrue(message!!.contains("Age"))
        assertTrue(message.contains("18..150"))
    }

    @Test
    fun `GIVEN InvalidRangeException with value above range WHEN created THEN has correct message`() {
        val exception = InvalidRangeException(InputField.Age, 200)

        val message = exception.message

        assertTrue(message!!.contains("Age"))
        assertTrue(message.contains("18..150"))
    }

    @Test
    fun `GIVEN InvalidRangeException WHEN getLocalizedErrorMessage is called THEN calls stringProvider invalidRangeError`() {
        val exception = InvalidRangeException(InputField.Age, 15)
        val expectedMessage = "Age is out of valid range"
        every { stringProvider.invalidRangeError(InputField.Age) } returns expectedMessage

        val result = exception.getLocalizedErrorMessage(stringProvider)

        assertEquals(expectedMessage, result)
        verify(exactly = 1) { stringProvider.invalidRangeError(InputField.Age) }
    }

    @Test
    fun `GIVEN InvalidRangeException with different values WHEN created THEN stores correct value`() {
        val exception1 = InvalidRangeException(InputField.Age, 5)
        val exception2 = InvalidRangeException(InputField.Age, 200)

        assertEquals(5, exception1.value)
        assertEquals(200, exception2.value)
    }

    @Test
    fun `GIVEN InvalidRangeException WHEN created THEN message contains range information`() {
        val exception = InvalidRangeException(InputField.Age, 15)

        val message = exception.message

        assertTrue(message!!.contains("18"))
        assertTrue(message.contains("150"))
    }

}
