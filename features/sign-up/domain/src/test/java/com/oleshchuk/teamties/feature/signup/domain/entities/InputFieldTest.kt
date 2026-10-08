package com.oleshchuk.teamties.feature.signup.domain.entities

import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooLongValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooShortValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.WeakPasswordException
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class InputFieldTest {

    @Test
    fun `GIVEN empty string WHEN Login validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.Login.validate("")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<EmptyFieldException>(exception)
        assertEquals(InputField.Login, exception.inputField)
    }

    @Test
    fun `GIVEN whitespace only WHEN Login validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.Login.validate("   ")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<EmptyFieldException>(exception)
    }

    @Test
    fun `GIVEN value below minChars WHEN Login validate is called THEN returns Failure with TooShortValueException`() {
        val result = InputField.Login.validate("abc")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooShortValueException>(exception)
        assertEquals(InputField.Login, exception.inputField)
    }

    @Test
    fun `GIVEN value at minChars WHEN Login validate is called THEN returns Success`() {
        val result = InputField.Login.validate("abcd")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value within range WHEN Login validate is called THEN returns Success`() {
        val result = InputField.Login.validate("testuser")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value at maxChars WHEN Login validate is called THEN returns Success`() {
        val result = InputField.Login.validate("a".repeat(16))

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value above maxChars WHEN Login validate is called THEN returns Failure with TooLongValueException`() {
        val result = InputField.Login.validate("a".repeat(17))

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooLongValueException>(exception)
        assertEquals(InputField.Login, exception.inputField)
    }

    @Test
    fun `GIVEN value with leading and trailing whitespace WHEN Login validate is called THEN whitespace is trimmed`() {
        val result = InputField.Login.validate("  user  ")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN empty string WHEN Password validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.Password.validate("")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<EmptyFieldException>(exception)
        assertEquals(InputField.Password, exception.inputField)
    }

    @Test
    fun `GIVEN whitespace only WHEN Password validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.Password.validate("   ")

        assertIs<ValidationResult.Failure>(result)
        assertIs<EmptyFieldException>(result.exceptions.first())
    }

    @Test
    fun `GIVEN value below minChars WHEN Password validate is called THEN returns Failure with TooShortValueException`() {
        val result = InputField.Password.validate("Pa1!xyz")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooShortValueException>(exception)
        assertEquals(InputField.Password, exception.inputField)
    }

    @Test
    fun `GIVEN value at minChars WHEN Password validate is called THEN returns Success`() {
        val result = InputField.Password.validate("Pa1!xyzw")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value within range WHEN Password validate is called THEN returns Success`() {
        val result = InputField.Password.validate("Password123!")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value at maxChars WHEN Password validate is called THEN returns Success`() {
        val result = InputField.Password.validate("Aa1!" + "a".repeat(20))

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value above maxChars WHEN Password validate is called THEN returns Failure with TooLongValueException`() {
        val result = InputField.Password.validate("a".repeat(25))

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooLongValueException>(exception)
        assertEquals(InputField.Password, exception.inputField)
    }

    @Test
    fun `GIVEN only lowercase letters WHEN Password validate is called THEN returns Failure with all other missing requirements`() {
        val result = InputField.Password.validate("onlylowercase")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.single()
        assertIs<WeakPasswordException>(exception)
        assertEquals(InputField.Password, exception.inputField)
        assertEquals(
            setOf(PasswordRequirement.Uppercase, PasswordRequirement.Digit, PasswordRequirement.SpecialChar),
            exception.missingRequirements,
        )
    }

    @Test
    fun `GIVEN digits only WHEN Password validate is called THEN returns Failure with WeakPasswordException`() {
        val result = InputField.Password.validate("12345678")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.single()
        assertIs<WeakPasswordException>(exception)
        assertEquals(
            setOf(PasswordRequirement.Lowercase, PasswordRequirement.Uppercase, PasswordRequirement.SpecialChar),
            exception.missingRequirements,
        )
    }

    @Test
    fun `GIVEN password without special char WHEN Password validate is called THEN only SpecialChar is missing`() {
        val result = InputField.Password.validate("Password123")

        assertIs<ValidationResult.Failure>(result)
        val exception = assertIs<WeakPasswordException>(result.exceptions.single())
        assertEquals(setOf(PasswordRequirement.SpecialChar), exception.missingRequirements)
    }

    @Test
    fun `GIVEN weak value WHEN RepeatPassword validate is called THEN returns Success`() {
        val result = InputField.RepeatPassword.validate("12345678")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value with leading and trailing whitespace WHEN Password validate is called THEN whitespace is trimmed`() {
        val result = InputField.Password.validate("  Passw0rd!  ")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN empty string WHEN RepeatPassword validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.RepeatPassword.validate("")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<EmptyFieldException>(exception)
        assertEquals(InputField.RepeatPassword, exception.inputField)
    }

    @Test
    fun `GIVEN whitespace only WHEN RepeatPassword validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.RepeatPassword.validate("   ")

        assertIs<ValidationResult.Failure>(result)
        assertIs<EmptyFieldException>(result.exceptions.first())
    }

    @Test
    fun `GIVEN value below minChars WHEN RepeatPassword validate is called THEN returns Failure with TooShortValueException`() {
        val result = InputField.RepeatPassword.validate("Pa1!xyz")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooShortValueException>(exception)
        assertEquals(InputField.RepeatPassword, exception.inputField)
    }

    @Test
    fun `GIVEN value at minChars WHEN RepeatPassword validate is called THEN returns Success`() {
        val result = InputField.RepeatPassword.validate("Pa1!xyzw")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value within range WHEN RepeatPassword validate is called THEN returns Success`() {
        val result = InputField.RepeatPassword.validate("Password123!")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value at maxChars WHEN RepeatPassword validate is called THEN returns Success`() {
        val result = InputField.RepeatPassword.validate("Aa1!" + "a".repeat(20))

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value above maxChars WHEN RepeatPassword validate is called THEN returns Failure with TooLongValueException`() {
        val result = InputField.RepeatPassword.validate("a".repeat(25))

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooLongValueException>(exception)
        assertEquals(InputField.RepeatPassword, exception.inputField)
    }

    @Test
    fun `GIVEN value with leading and trailing whitespace WHEN RepeatPassword validate is called THEN whitespace is trimmed`() {
        val result = InputField.RepeatPassword.validate("  password  ")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN empty string WHEN FirstName validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.FirstName.validate("")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<EmptyFieldException>(exception)
        assertEquals(InputField.FirstName, exception.inputField)
    }

    @Test
    fun `GIVEN whitespace only WHEN FirstName validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.FirstName.validate("   ")

        assertIs<ValidationResult.Failure>(result)
        assertIs<EmptyFieldException>(result.exceptions.first())
    }

    @Test
    fun `GIVEN value below minChars WHEN FirstName validate is called THEN returns Failure with TooShortValueException`() {
        val result = InputField.FirstName.validate("J")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooShortValueException>(exception)
        assertEquals(InputField.FirstName, exception.inputField)
    }

    @Test
    fun `GIVEN value at minChars WHEN FirstName validate is called THEN returns Success`() {
        val result = InputField.FirstName.validate("Jo")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value within range WHEN FirstName validate is called THEN returns Success`() {
        val result = InputField.FirstName.validate("John")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value at maxChars WHEN FirstName validate is called THEN returns Success`() {
        val result = InputField.FirstName.validate("a".repeat(32))

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value above maxChars WHEN FirstName validate is called THEN returns Failure with TooLongValueException`() {
        val result = InputField.FirstName.validate("a".repeat(33))

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooLongValueException>(exception)
        assertEquals(InputField.FirstName, exception.inputField)
    }

    @Test
    fun `GIVEN value with leading and trailing whitespace WHEN FirstName validate is called THEN whitespace is trimmed`() {
        val result = InputField.FirstName.validate("  John  ")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN empty string WHEN LastName validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.LastName.validate("")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<EmptyFieldException>(exception)
        assertEquals(InputField.LastName, exception.inputField)
    }

    @Test
    fun `GIVEN whitespace only WHEN LastName validate is called THEN returns Failure with EmptyFieldException`() {
        val result = InputField.LastName.validate("   ")

        assertIs<ValidationResult.Failure>(result)
        assertIs<EmptyFieldException>(result.exceptions.first())
    }

    @Test
    fun `GIVEN value below minChars WHEN LastName validate is called THEN returns Failure with TooShortValueException`() {
        val result = InputField.LastName.validate("Doe")

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooShortValueException>(exception)
        assertEquals(InputField.LastName, exception.inputField)
    }

    @Test
    fun `GIVEN value at minChars WHEN LastName validate is called THEN returns Success`() {
        val result = InputField.LastName.validate("Doee")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value within range WHEN LastName validate is called THEN returns Success`() {
        val result = InputField.LastName.validate("Smith")

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value at maxChars WHEN LastName validate is called THEN returns Success`() {
        val result = InputField.LastName.validate("a".repeat(32))

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value above maxChars WHEN LastName validate is called THEN returns Failure with TooLongValueException`() {
        val result = InputField.LastName.validate("a".repeat(33))

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooLongValueException>(exception)
        assertEquals(InputField.LastName, exception.inputField)
    }

    @Test
    fun `GIVEN value with leading and trailing whitespace WHEN LastName validate is called THEN whitespace is trimmed`() {
        val result = InputField.LastName.validate("  Smith  ")

        assertIs<ValidationResult.Success>(result)
    }
}
