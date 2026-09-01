package com.oleshchuk.teamties.feature.signin.domain.exceptions

import com.oleshchuk.teamties.feature.signin.domain.entities.InputField
import com.oleshchuk.teamties.feature.signin.domain.resources.SignInStringProvider
import com.oleshchuk.teamties.feature.signin.domain.exceptions.base.AbstractSignInAppException

/**
 * The [inputField] is empty.
 */
class EmptyFieldException(
    val inputField: InputField,
) : AbstractSignInAppException("Input field '$inputField' is empty") {

    override fun getLocalizedErrorMessage(stringProvider: SignInStringProvider): String {
        return stringProvider.emptyFieldError(inputField)
    }

}
