package com.oleshchuk.teamties.feature.signin.domain.exceptions.base

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException
import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.feature.signin.domain.resources.SignInStringProvider

abstract class AbstractSignInAppException(
    message: String,
    cause: Throwable? = null,
) : AbstractAppException(message, cause), WithLocalizedMessage {

    override fun getLocalizedErrorMessage(stringProviderStore: StringProviderStore): String {
        return getLocalizedErrorMessage(stringProviderStore<SignInStringProvider>())
    }

    abstract fun getLocalizedErrorMessage(stringProvider: SignInStringProvider): String
}
