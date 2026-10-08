package com.oleshchuk.teamties.feature.signup.domain.entities

import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult.Failure
import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.InvalidRangeException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooLongValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooShortValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.WeakPasswordException

sealed interface InputField<T : Any> {

    fun validate(value: T): ValidationResult

    sealed class Text(
        val minChars: Int,
        val maxChars: Int,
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

    sealed class Number(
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
        minChars = 4,
        maxChars = 16,
    )

    data object Password : Text(
        minChars = MIN_PASSWORD_LENGTH,
        maxChars = MAX_PASSWORD_LENGTH,
    ) {
        override fun validate(value: String): ValidationResult {
            val lengthResult = super.validate(value)
            if (lengthResult is Failure) return lengthResult
            val missingRequirements = PasswordRequirement.missingIn(value.trim())
            return if (missingRequirements.isEmpty()) {
                ValidationResult.Success
            } else {
                Failure(WeakPasswordException(missingRequirements))
            }
        }
    }

    data object RepeatPassword : Text(
        minChars = MIN_PASSWORD_LENGTH,
        maxChars = MAX_PASSWORD_LENGTH,
    )

    data object FirstName : Text(
        minChars = 2,
        maxChars = 32,
    )

    data object LastName : Text(
        minChars = 4,
        maxChars = 32,
    )

    data object Age : Number(
        range = 18..150
    )

}

private const val MIN_PASSWORD_LENGTH = 8
private const val MAX_PASSWORD_LENGTH = 24
