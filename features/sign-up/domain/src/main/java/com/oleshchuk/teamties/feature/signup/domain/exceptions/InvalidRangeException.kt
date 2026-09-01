package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider

/**
 * A numeric [value] is out of available range of [inputField].
 */
class InvalidRangeException(
    override val inputField: InputField.Number,
    val value: Int,
) : AbstractValidationException(
    message = "$inputField should be in range ${inputField.range}"
) {

    override fun getLocalizedErrorMessage(stringProvider: SignUpStringProvider): String {
        return stringProvider.invalidRangeError(inputField)
    }

}
