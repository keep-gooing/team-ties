package com.oleshchuk.teamties.core.essentials.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

/**
 * Something strange happened within the app, e.g. unexpected error, bugs, etc.
 */
class UnknownException(
    cause: Throwable
): AbstractAppException("Unknown exception", cause)
