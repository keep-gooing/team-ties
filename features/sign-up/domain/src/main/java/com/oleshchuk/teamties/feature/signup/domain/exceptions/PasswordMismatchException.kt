package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider

/**
 * Passwords are not the same in Password and RepeatPassword text inputs.
 */
class PasswordMismatchException : AbstractValidationException(
    message = "Password mismatch error!"
) {

    override val inputField = InputField.RepeatPassword

    override fun getLocalizedErrorMessage(stringProvider: SignUpStringProvider): String {
        return stringProvider.passwordMismatchError
    }

}
