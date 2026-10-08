package com.oleshchuk.teamties.feature.signup.presentation.resources

import android.content.Context
import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.entities.PasswordRequirement
import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.InvalidRangeException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.LoginAlreadyExistsException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.PasswordMismatchException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooLongValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooShortValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.WeakPasswordException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException
import com.oleshchuk.teamties.feature.signup.presentation.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SignUpStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : SignUpStringProvider {

    override fun fieldName(field: InputField<*>): String {
        val resId = when (field) {
            InputField.Login -> R.string.signup_login
            InputField.Password -> R.string.signup_password
            InputField.RepeatPassword -> R.string.signup_repeat_password
            InputField.FirstName -> R.string.signup_first_name
            InputField.LastName -> R.string.signup_last_name
            InputField.Age -> R.string.signup_age
        }
        return context.getString(resId)
    }

    override fun validationError(exception: AbstractValidationException): String {
        val field = exception.inputField
        return when (exception) {
            is EmptyFieldException -> context.getString(R.string.signup_empty_field_error, fieldName(field))
            is TooShortValueException -> context.getString(
                R.string.signup_too_short_value_error, fieldName(field), exception.inputField.minChars,
            )
            is TooLongValueException -> context.getString(
                R.string.signup_too_long_value_error, fieldName(field), exception.inputField.maxChars,
            )
            is InvalidRangeException -> context.getString(
                R.string.signup_invalid_range_error,
                fieldName(field),
                exception.inputField.range.first,
                exception.inputField.range.last,
            )
            is LoginAlreadyExistsException -> context.getString(R.string.signup_login_already_exists_error)
            is PasswordMismatchException -> context.getString(R.string.signup_password_mismatch_error)
            is WeakPasswordException -> context.getString(
                R.string.signup_weak_password_error,
                exception.missingRequirements.joinToString(", ", transform = ::requirementName),
            )
            else -> exception.message.orEmpty()
        }
    }

    private fun requirementName(requirement: PasswordRequirement): String {
        val resId = when (requirement) {
            PasswordRequirement.Lowercase -> R.string.signup_password_requirement_lowercase
            PasswordRequirement.Uppercase -> R.string.signup_password_requirement_uppercase
            PasswordRequirement.Digit -> R.string.signup_password_requirement_digit
            PasswordRequirement.SpecialChar -> R.string.signup_password_requirement_special_char
        }
        return context.getString(resId)
    }

}
