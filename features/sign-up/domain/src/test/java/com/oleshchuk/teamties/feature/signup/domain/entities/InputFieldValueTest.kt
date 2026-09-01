package com.oleshchuk.teamties.feature.signup.domain.entities

import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.InvalidRangeException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooLongValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooShortValueException
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class InputFieldValueTest {

    @Test
    fun `GIVEN valid text field value WHEN validate is called THEN delegates to inputField validate with correct value`() {
        val fieldValue = InputFieldValue(InputField.Login, "validuser")

        val result = fieldValue.validate()

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN invalid text field value WHEN validate is called THEN delegates to inputField validate and returns Failure`() {
        val fieldValue = InputFieldValue(InputField.Login, "")

        val result = fieldValue.validate()

        assertIs<ValidationResult.Failure>(result)
        assertIs<EmptyFieldException>(result.exceptions.first())
    }

    @Test
    fun `GIVEN too short text field value WHEN validate is called THEN returns Failure with TooShortValueException`() {
        val fieldValue = InputFieldValue(InputField.Password, "abc")

        val result = fieldValue.validate()

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooShortValueException>(exception)
        assertEquals("abc", exception.value)
    }

    @Test
    fun `GIVEN too long text field value WHEN validate is called THEN returns Failure with TooLongValueException`() {
        val fieldValue = InputFieldValue(InputField.Login, "a".repeat(20))

        val result = fieldValue.validate()

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<TooLongValueException>(exception)
    }

    @Test
    fun `GIVEN valid number field value WHEN validate is called THEN delegates to inputField validate with correct value`() {
        val fieldValue = InputFieldValue(InputField.Age, 25)

        val result = fieldValue.validate()

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN invalid number field value WHEN validate is called THEN delegates to inputField validate and returns Failure`() {
        val fieldValue = InputFieldValue(InputField.Age, 15)

        val result = fieldValue.validate()

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<InvalidRangeException>(exception)
        assertEquals(15, exception.value)
    }

    @Test
    fun `GIVEN FirstName field with valid value WHEN validate is called THEN returns Success`() {
        val fieldValue = InputFieldValue(InputField.FirstName, "John")

        val result = fieldValue.validate()

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN LastName field with invalid value WHEN validate is called THEN returns Failure`() {
        val fieldValue = InputFieldValue(InputField.LastName, "Smi")

        val result = fieldValue.validate()

        assertIs<ValidationResult.Failure>(result)
        assertIs<TooShortValueException>(result.exceptions.first())
    }

    @Test
    fun `GIVEN RepeatPassword field with valid value WHEN validate is called THEN returns Success`() {
        val fieldValue = InputFieldValue(InputField.RepeatPassword, "password123")

        val result = fieldValue.validate()

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN Age field at boundary values WHEN validate is called THEN returns Success`() {
        val minAgeFieldValue = InputFieldValue(InputField.Age, 18)
        val maxAgeFieldValue = InputFieldValue(InputField.Age, 150)

        val minResult = minAgeFieldValue.validate()
        val maxResult = maxAgeFieldValue.validate()

        assertIs<ValidationResult.Success>(minResult)
        assertIs<ValidationResult.Success>(maxResult)
    }
}
