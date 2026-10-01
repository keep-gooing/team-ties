package com.oleshchuk.teamties.feature.signin.domain.exceptions.base

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

abstract class AbstractSignInAppException(
    message: String,
    cause: Throwable? = null,
) : AbstractAppException(message, cause)
