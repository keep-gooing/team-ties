package com.oleshchuk.teamties.feature.signup.domain.exceptions.base

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

abstract class AbstractSignUpAppException(
    message: String,
    cause: Throwable? = null,
) : AbstractAppException(message, cause)
