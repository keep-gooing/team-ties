package com.oleshchuk.teamties.feature.signup.domain.entities

import com.oleshchuk.teamties.feature.signup.domain.exceptions.InvalidRangeException
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class InputFieldAgeTest {

    @Test
    fun `GIVEN value below range WHEN Age validate is called THEN returns Failure with InvalidRangeException`() {
        val result = InputField.Age.validate(17)

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<InvalidRangeException>(exception)
        assertEquals(InputField.Age, exception.inputField)
        assertEquals(17, exception.value)
    }

    @Test
    fun `GIVEN value at minimum WHEN Age validate is called THEN returns Success`() {
        val result = InputField.Age.validate(18)

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value within range WHEN Age validate is called THEN returns Success`() {
        val result = InputField.Age.validate(25)

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value at maximum WHEN Age validate is called THEN returns Success`() {
        val result = InputField.Age.validate(150)

        assertIs<ValidationResult.Success>(result)
    }

    @Test
    fun `GIVEN value above range WHEN Age validate is called THEN returns Failure with InvalidRangeException`() {
        val result = InputField.Age.validate(151)

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<InvalidRangeException>(exception)
        assertEquals(InputField.Age, exception.inputField)
        assertEquals(151, exception.value)
    }

    @Test
    fun `GIVEN value far below range WHEN Age validate is called THEN returns Failure with InvalidRangeException`() {
        val result = InputField.Age.validate(5)

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<InvalidRangeException>(exception)
        assertEquals(5, exception.value)
    }

    @Test
    fun `GIVEN value far above range WHEN Age validate is called THEN returns Failure with InvalidRangeException`() {
        val result = InputField.Age.validate(200)

        assertIs<ValidationResult.Failure>(result)
        val exception = result.exceptions.first()
        assertIs<InvalidRangeException>(exception)
        assertEquals(200, exception.value)
    }
}
