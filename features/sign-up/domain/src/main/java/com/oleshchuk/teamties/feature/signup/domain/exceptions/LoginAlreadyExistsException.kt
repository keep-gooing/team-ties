package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider

/**
 * There is an existing account with such [login].
 */
class LoginAlreadyExistsException(
    val login: String,
) : AbstractValidationException(
    message = "Login \"$login\" already exists."
) {

    override val inputField = InputField.Login

    override fun getLocalizedErrorMessage(stringProvider: SignUpStringProvider): String {
        return stringProvider.loginAlreadyExistsError
    }

}
