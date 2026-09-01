package com.oleshchuk.teamties.core.essentials.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractCoreAppException
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider

/**
 * Represents an invalid response from the remote server.
 */
class InvalidBackendResponseException(
    cause: Throwable? = null,
) : AbstractCoreAppException("Can't parse server response", cause) {

    override fun getLocalizedErrorMessage(stringProvider: CoreStringProvider): String {
        return stringProvider.invalidBackendResponseErrorMessage
    }

}
