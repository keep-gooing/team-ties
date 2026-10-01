package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException

class PasswordMismatchException : AbstractValidationException(
    message = "Password mismatch error!"
) {

    override val inputField = InputField.RepeatPassword

}
