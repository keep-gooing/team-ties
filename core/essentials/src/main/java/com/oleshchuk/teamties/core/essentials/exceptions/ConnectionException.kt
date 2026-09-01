package com.oleshchuk.teamties.core.essentials.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractCoreAppException
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider

/**
 * Internet connection error, e.g. remote server is not accessible or a connection
 * is not available for some reason.
 */
class ConnectionException(
    cause: Throwable? = null,
) : AbstractCoreAppException("Network connection error", cause) {

    override fun getLocalizedErrorMessage(stringProvider: CoreStringProvider): String {
        return stringProvider.connectionErrorMessage
    }

}
