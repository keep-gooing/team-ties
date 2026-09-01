package com.oleshchuk.teamties.feature.signup.domain.entities

import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult.Companion.combined
import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.LoginAlreadyExistsException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.PasswordMismatchException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooShortValueException
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ValidationResultTest {

    @Test
    fun `GIVEN Success plus exception WHEN plus operator is used THEN returns Failure with single exception`() {
        val exception = PasswordMismatchException()

        val result = ValidationResult.Success + exception

        assertIs<ValidationResult.Failure>(result)
        assertEquals(1, result.exceptions.size)
        assertEquals(exception, result.exceptions.first())
    }

    @Test
    fun `GIVEN Failure plus exception WHEN plus operator is used THEN returns Failure with combined exceptions`() {
        val firstException = PasswordMismatchException()
        val secondException = EmptyFieldException(InputField.Login)
        val initialFailure = ValidationResult.Failure(firstException)

        val result = initialFailure + secondException

        assertIs<ValidationResult.Failure>(result)
        assertEquals(2, result.exceptions.size)
        assertEquals(firstException, result.exceptions[0])
        assertEquals(secondException, result.exceptions[1])
    }

    @Test
    fun `GIVEN Failure with multiple exceptions plus new exception WHEN plus operator is used THEN all exceptions are combined`() {
        val firstException = PasswordMismatchException()
        val secondException = EmptyFieldException(InputField.Login)
        val thirdException = LoginAlreadyExistsException("testuser")
        val initialFailure = ValidationResult.Failure(listOf(firstException, secondException))

        val result = initialFailure + thirdException

        assertIs<ValidationResult.Failure>(result)
        assertEquals(3, result.exceptions.size)
        assertEquals(firstException, result.exceptions[0])
        assertEquals(secondException, result.exceptions[1])
        assertEquals(thirdException, result.exceptions[2])
    }

    @Test
    fun `GIVEN list of all Success results WHEN combined is called THEN returns Success`() {
        val results = listOf(
            ValidationResult.Success,
            ValidationResult.Success,
            ValidationResult.Success
        )

        val combined = results.combined()

        assertIs<ValidationResult.Success>(combined)
    }

    @Test
    fun `GIVEN list with one Failure WHEN combined is called THEN returns Failure with that exception`() {
        val exception = PasswordMismatchException()
        val results = listOf(
            ValidationResult.Success,
            ValidationResult.Failure(exception),
            ValidationResult.Success
        )

        val combined = results.combined()

        assertIs<ValidationResult.Failure>(combined)
        assertEquals(1, combined.exceptions.size)
        assertEquals(exception, combined.exceptions.first())
    }

    @Test
    fun `GIVEN list with multiple Failures WHEN combined is called THEN returns Failure with all exceptions`() {
        val firstException = PasswordMismatchException()
        val secondException = EmptyFieldException(InputField.Login)
        val thirdException = TooShortValueException(InputField.Password, "abc")
        val results = listOf(
            ValidationResult.Success,
            ValidationResult.Failure(firstException),
            ValidationResult.Failure(secondException),
            ValidationResult.Success,
            ValidationResult.Failure(thirdException)
        )

        val combined = results.combined()

        assertIs<ValidationResult.Failure>(combined)
        assertEquals(3, combined.exceptions.size)
        assertTrue(combined.exceptions.contains(firstException))
        assertTrue(combined.exceptions.contains(secondException))
        assertTrue(combined.exceptions.contains(thirdException))
    }

    @Test
    fun `GIVEN empty list WHEN combined is called THEN returns Success`() {
        val results = emptyList<ValidationResult>()

        val combined = results.combined()

        assertIs<ValidationResult.Success>(combined)
    }

    @Test
    fun `GIVEN Failure with multiple exceptions in list WHEN combined is called THEN all exceptions are flattened`() {
        val firstException = PasswordMismatchException()
        val secondException = EmptyFieldException(InputField.Login)
        val thirdException = TooShortValueException(InputField.Password, "abc")
        val fourthException = LoginAlreadyExistsException("testuser")
        val results = listOf(
            ValidationResult.Failure(listOf(firstException, secondException)),
            ValidationResult.Success,
            ValidationResult.Failure(listOf(thirdException, fourthException))
        )

        val combined = results.combined()

        assertIs<ValidationResult.Failure>(combined)
        assertEquals(4, combined.exceptions.size)
        assertEquals(firstException, combined.exceptions[0])
        assertEquals(secondException, combined.exceptions[1])
        assertEquals(thirdException, combined.exceptions[2])
        assertEquals(fourthException, combined.exceptions[3])
    }

    @Test
    fun `GIVEN single Success in list WHEN combined is called THEN returns Success`() {
        val results = listOf(ValidationResult.Success)

        val combined = results.combined()

        assertIs<ValidationResult.Success>(combined)
    }

    @Test
    fun `GIVEN single Failure in list WHEN combined is called THEN returns Failure with that exception`() {
        val exception = PasswordMismatchException()
        val results = listOf(ValidationResult.Failure(exception))

        val combined = results.combined()

        assertIs<ValidationResult.Failure>(combined)
        assertEquals(1, combined.exceptions.size)
        assertEquals(exception, combined.exceptions.first())
    }

    @Test
    fun `GIVEN Failure constructor with single exception WHEN created THEN contains that exception in list`() {
        val exception = PasswordMismatchException()

        val failure = ValidationResult.Failure(exception)

        assertEquals(1, failure.exceptions.size)
        assertEquals(exception, failure.exceptions.first())
    }

    @Test
    fun `GIVEN Failure constructor with exception list WHEN created THEN contains all exceptions`() {
        val firstException = PasswordMismatchException()
        val secondException = EmptyFieldException(InputField.Login)
        val exceptions = listOf(firstException, secondException)

        val failure = ValidationResult.Failure(exceptions)

        assertEquals(2, failure.exceptions.size)
        assertEquals(firstException, failure.exceptions[0])
        assertEquals(secondException, failure.exceptions[1])
    }
}
