package com.oleshchuk.teamties.feature.signin.domain.exceptions

import com.oleshchuk.teamties.feature.signin.domain.resources.SignInStringProvider
import com.oleshchuk.teamties.feature.signin.domain.exceptions.base.AbstractSignInAppException

/**
 * A user has entered invalid login and/or password.
 */
class InvalidCredentialsException(
    cause: Throwable? = null,
) : AbstractSignInAppException("Invalid login or password", cause) {

    override fun getLocalizedErrorMessage(stringProvider: SignInStringProvider): String {
        return stringProvider.invalidCredentialsError
    }

}
