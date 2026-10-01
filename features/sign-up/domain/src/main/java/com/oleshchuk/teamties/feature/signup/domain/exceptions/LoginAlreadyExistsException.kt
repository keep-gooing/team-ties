package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException

class LoginAlreadyExistsException(
    val login: String,
) : AbstractValidationException(
    message = "Login \"$login\" already exists."
) {

    override val inputField = InputField.Login

}
