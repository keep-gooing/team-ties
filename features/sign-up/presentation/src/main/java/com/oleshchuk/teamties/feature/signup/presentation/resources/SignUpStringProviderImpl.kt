package com.oleshchuk.teamties.feature.signup.presentation.resources

import android.content.Context
import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider
import com.oleshchuk.teamties.feature.signup.presentation.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SignUpStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
): SignUpStringProvider {

    override val loginField: String = context.getString(R.string.signup_login)
    override val passwordField: String = context.getString(R.string.signup_password)
    override val repeatPasswordField: String = context.getString(R.string.signup_repeat_password)
    override val firstNameField: String = context.getString(R.string.signup_first_name)
    override val lastNameField: String = context.getString(R.string.signup_last_name)
    override val ageField: String = context.getString(R.string.signup_age)
    override val loginAlreadyExistsError: String = context.getString(R.string.signup_login_already_exists_error)
    override val passwordMismatchError: String = context.getString(R.string.signup_password_mismatch_error)

    override fun emptyFieldError(field: InputField.Text): String {
        val fieldName = field.fieldName(this)
        return context.getString(R.string.signup_empty_field_error, fieldName)
    }

    override fun invalidRangeError(field: InputField.Number): String {
        val fieldName = field.fieldName(this)
        return context.getString(R.string.signup_invalid_range_error, fieldName, field.range.first, field.range.last)
    }

    override fun tooLongValueError(field: InputField.Text): String {
        val fieldName = field.fieldName(this)
        return context.getString(R.string.signup_too_long_value_error, fieldName, field.maxChars)
    }

    override fun tooShortValueError(field: InputField.Text): String {
        val fieldName = field.fieldName(this)
        return context.getString(R.string.signup_too_short_value_error, fieldName, field.minChars)
    }

}
