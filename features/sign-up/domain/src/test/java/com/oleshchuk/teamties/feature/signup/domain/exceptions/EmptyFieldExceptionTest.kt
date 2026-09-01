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

class EmptyFieldExceptionTest {

    @MockK
    private lateinit var stringProvider: SignUpStringProvider

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)
    }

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

    @Test
    fun `GIVEN EmptyFieldException WHEN getLocalizedErrorMessage is called THEN calls stringProvider emptyFieldError`() {
        val exception = EmptyFieldException(InputField.Login)
        val expectedMessage = "Login field is empty"
        every { stringProvider.emptyFieldError(InputField.Login) } returns expectedMessage

        val result = exception.getLocalizedErrorMessage(stringProvider)

        assertEquals(expectedMessage, result)
        verify(exactly = 1) { stringProvider.emptyFieldError(InputField.Login) }
    }

    @Test
    fun `GIVEN EmptyFieldException with Password WHEN getLocalizedErrorMessage is called THEN calls stringProvider with correct field`() {
        val exception = EmptyFieldException(InputField.Password)
        val expectedMessage = "Password field is empty"
        every { stringProvider.emptyFieldError(InputField.Password) } returns expectedMessage

        val result = exception.getLocalizedErrorMessage(stringProvider)

        assertEquals(expectedMessage, result)
        verify(exactly = 1) { stringProvider.emptyFieldError(InputField.Password) }
    }

    @Test
    fun `GIVEN EmptyFieldException with RepeatPassword WHEN getLocalizedErrorMessage is called THEN returns correct message`() {
        val exception = EmptyFieldException(InputField.RepeatPassword)
        val expectedMessage = "Repeat password field is empty"
        every { stringProvider.emptyFieldError(InputField.RepeatPassword) } returns expectedMessage

        val result = exception.getLocalizedErrorMessage(stringProvider)

        assertEquals(expectedMessage, result)
    }
}
