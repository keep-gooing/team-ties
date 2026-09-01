package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider

/**
 * The [value] is longer than the max available text length of the [inputField].
 */
class TooLongValueException(
    override val inputField: InputField.Text,
    val value: String,
) : AbstractValidationException(
    message = "$inputField is too long (max required chars = ${inputField.maxChars}, current length = ${value.length})"
) {

    override fun getLocalizedErrorMessage(stringProvider: SignUpStringProvider): String {
        return stringProvider.tooLongValueError(inputField)
    }

}
