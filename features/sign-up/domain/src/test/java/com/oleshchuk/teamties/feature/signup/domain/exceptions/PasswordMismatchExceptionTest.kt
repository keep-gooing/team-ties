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

class PasswordMismatchExceptionTest {

    @MockK
    private lateinit var stringProvider: SignUpStringProvider

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)
    }

    @Test
    fun `GIVEN PasswordMismatchException WHEN created THEN has inputField as RepeatPassword`() {
        val exception = PasswordMismatchException()

        assertEquals(InputField.RepeatPassword, exception.inputField)
    }

    @Test
    fun `GIVEN PasswordMismatchException WHEN created THEN has correct message`() {
        val exception = PasswordMismatchException()

        val message = exception.message

        assertTrue(message!!.contains("Password mismatch"))
    }

    @Test
    fun `GIVEN PasswordMismatchException WHEN getLocalizedErrorMessage is called THEN calls stringProvider passwordMismatchError`() {
        val exception = PasswordMismatchException()
        val expectedMessage = "Passwords do not match"
        every { stringProvider.passwordMismatchError } returns expectedMessage

        val result = exception.getLocalizedErrorMessage(stringProvider)

        assertEquals(expectedMessage, result)
        verify(exactly = 1) { stringProvider.passwordMismatchError }
    }

    @Test
    fun `GIVEN PasswordMismatchException WHEN getLocalizedErrorMessage is called with different message THEN returns correct localized message`() {
        val exception = PasswordMismatchException()
        val expectedMessage = "Les mots de passe ne correspondent pas"
        every { stringProvider.passwordMismatchError } returns expectedMessage

        val result = exception.getLocalizedErrorMessage(stringProvider)

        assertEquals(expectedMessage, result)
    }

    @Test
    fun `GIVEN multiple PasswordMismatchException instances WHEN created THEN all have same inputField`() {
        val exception1 = PasswordMismatchException()
        val exception2 = PasswordMismatchException()

        assertEquals(exception1.inputField, exception2.inputField)
        assertEquals(InputField.RepeatPassword, exception1.inputField)
        assertEquals(InputField.RepeatPassword, exception2.inputField)
    }

}
