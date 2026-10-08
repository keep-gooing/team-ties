package com.oleshchuk.teamties.feature.signup.presentation.resources

import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.entities.PasswordRequirement
import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.InvalidRangeException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.LoginAlreadyExistsException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.PasswordMismatchException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooLongValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooShortValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.WeakPasswordException
import org.junit.Assert.assertEquals
import org.junit.Test

class SignUpStringProviderImplTest : AbstractComposableTest() {

    @Test
    fun `GIVEN each input field WHEN fieldName THEN return localized name`() = runTest {
        val provider = SignUpStringProviderImpl(context)

        assertEquals("Login", provider.fieldName(InputField.Login))
        assertEquals("Password", provider.fieldName(InputField.Password))
        assertEquals("Repeat Password", provider.fieldName(InputField.RepeatPassword))
        assertEquals("First Name", provider.fieldName(InputField.FirstName))
        assertEquals("Last Name", provider.fieldName(InputField.LastName))
        assertEquals("Age", provider.fieldName(InputField.Age))
    }

    @Test
    fun `GIVEN validation exceptions WHEN validationError THEN return localized messages`() = runTest {
        val provider = SignUpStringProviderImpl(context)

        assertEquals("Login is empty", provider.validationError(EmptyFieldException(InputField.Login)))
        assertEquals(
            "Password is too short (minimum 8 characters)",
            provider.validationError(TooShortValueException(InputField.Password, "123")),
        )
        assertEquals(
            "First Name is too long (maximum 32 characters)",
            provider.validationError(TooLongValueException(InputField.FirstName, "a".repeat(40))),
        )
        assertEquals(
            "Age must be between 18 and 150",
            provider.validationError(InvalidRangeException(InputField.Age, 5)),
        )
        assertEquals("This login already exists", provider.validationError(LoginAlreadyExistsException("alice")))
        assertEquals("Passwords do not match", provider.validationError(PasswordMismatchException()))
        assertEquals(
            "Password is too weak. Add: an uppercase letter, a digit",
            provider.validationError(
                WeakPasswordException(setOf(PasswordRequirement.Uppercase, PasswordRequirement.Digit)),
            ),
        )
    }

}
