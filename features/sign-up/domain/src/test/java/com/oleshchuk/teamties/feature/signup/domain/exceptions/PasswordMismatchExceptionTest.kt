package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PasswordMismatchExceptionTest {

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
    fun `GIVEN multiple PasswordMismatchException instances WHEN created THEN all have same inputField`() {
        val exception1 = PasswordMismatchException()
        val exception2 = PasswordMismatchException()

        assertEquals(exception1.inputField, exception2.inputField)
        assertEquals(InputField.RepeatPassword, exception1.inputField)
        assertEquals(InputField.RepeatPassword, exception2.inputField)
    }

}
