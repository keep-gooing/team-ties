package com.oleshchuk.teamties.core.essentials.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

class UnknownException(
    cause: Throwable
): AbstractAppException("Unknown exception", cause)
