package com.oleshchuk.teamties.feature.signup.domain.entities

import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult.Failure
import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.InvalidRangeException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooLongValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooShortValueException
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider

/**
 * Represents any input field within the Sign-Up feature.
 */
sealed interface InputField<T : Any> {

    /**
     * Localized name of the input field.
     */
    val fieldName: SignUpStringProvider.() -> String

    /**
     * Validate the specified [value], entered into this input field.
     */
    fun validate(value: T): ValidationResult

    /**
     * Subtype for all text input fields.
     */
    sealed class Text(
        override val fieldName: SignUpStringProvider.() -> String,
        val minChars: Int, // <-- can be also replaced by IntRange
        val maxChars: Int, //
    ) : InputField<String> {

        override fun validate(value: String): ValidationResult {
            val trimmedValue = value.trim()
            return when {
                trimmedValue.isEmpty() -> Failure(EmptyFieldException(this))
                trimmedValue.length < minChars -> Failure(TooShortValueException(this, trimmedValue))
                trimmedValue.length > maxChars -> Failure(TooLongValueException(this, trimmedValue))
                else -> ValidationResult.Success
            }
        }

    }

    /**
     * Subtype for all int input fields.
     */
    sealed class Number(
        override val fieldName: SignUpStringProvider.() -> String,
        val range: IntRange = Int.MIN_VALUE..Int.MAX_VALUE,
    ) : InputField<Int> {
        override fun validate(value: Int): ValidationResult {
            return if (value in range) {
                ValidationResult.Success
            } else {
                Failure(InvalidRangeException(this, value))
            }
        }
    }

    data object Login : Text(
        fieldName = { loginField },
        minChars = 4,
        maxChars = 16,
    )

    data object Password : Text(
        fieldName = { passwordField },
        minChars = MIN_PASSWORD_LENGTH,
        maxChars = MAX_PASSWORD_LENGTH,
    )

    data object RepeatPassword : Text(
        fieldName = { repeatPasswordField },
        minChars = MIN_PASSWORD_LENGTH,
        maxChars = MAX_PASSWORD_LENGTH,
    )

    data object FirstName : Text(
        fieldName = { firstNameField },
        minChars = 2,
        maxChars = 32,
    )

    data object LastName : Text(
        fieldName = { lastNameField },
        minChars = 4,
        maxChars = 32,
    )

    data object Age : Number(
        fieldName = { ageField },
        range = 18..150
    )

}

private const val MIN_PASSWORD_LENGTH = 6
private const val MAX_PASSWORD_LENGTH = 24
