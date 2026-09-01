package com.oleshchuk.teamties.data.accounts.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

class LoginNotAvailableDataException(
    cause: Throwable
) : AbstractAppException(
    message = "Login is not available",
    cause = cause,
)
