package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider

/**
 * The [value] is shorter than the min possible text length of the [inputField].
 */
class TooShortValueException(
    override val inputField: InputField.Text,
    val value: String,
) : AbstractValidationException(
    message = "$inputField is too short (min required chars = ${inputField.minChars}, current length = ${value.length})"
) {

    override fun getLocalizedErrorMessage(stringProvider: SignUpStringProvider): String {
        return stringProvider.tooShortValueError(inputField)
    }

}
