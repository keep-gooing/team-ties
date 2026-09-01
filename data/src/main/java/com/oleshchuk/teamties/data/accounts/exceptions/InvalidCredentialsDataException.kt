package com.oleshchuk.teamties.data.accounts.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

class InvalidCredentialsDataException(
    cause: Throwable
) : AbstractAppException("Invalid login and/or password", cause)
