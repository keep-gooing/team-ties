package com.oleshchuk.teamties.feature.signin.domain.exceptions

import com.oleshchuk.teamties.feature.signin.domain.exceptions.base.AbstractSignInAppException

class InvalidCredentialsException(
    cause: Throwable? = null,
) : AbstractSignInAppException("Invalid login or password", cause)
