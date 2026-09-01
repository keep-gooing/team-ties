package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider

/**
 * A value within text [inputField] is blank.
 */
class EmptyFieldException(
    override val inputField: InputField.Text,
) : AbstractValidationException(
    message = "$inputField is empty"
) {

    override fun getLocalizedErrorMessage(stringProvider: SignUpStringProvider): String {
        return stringProvider.emptyFieldError(inputField)
    }

}
