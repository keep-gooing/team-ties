package com.oleshchuk.teamties.feature.signup.domain.exceptions.base

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException
import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider

abstract class AbstractSignUpAppException(
    message: String,
    cause: Throwable? = null,
) : AbstractAppException(message, cause), WithLocalizedMessage {

    override fun getLocalizedErrorMessage(stringProviderStore: StringProviderStore): String {
        return getLocalizedErrorMessage(stringProviderStore<SignUpStringProvider>())
    }

    abstract fun getLocalizedErrorMessage(stringProvider: SignUpStringProvider): String
}
