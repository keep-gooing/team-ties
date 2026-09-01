package com.oleshchuk.teamties.core.essentials.exceptions

import com.oleshchuk.teamties.core.essentials.entities.HttpCode
import com.oleshchuk.teamties.core.essentials.entities.ServerCode
import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractCoreAppException
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider

/**
 * Represents a remote backend error.
 */
class BackendException(
    val httpCode: HttpCode = HttpCode(400),
    val serverCode: ServerCode = ServerCode(""),
    val backendMessage: String = "",
    cause: Throwable? = null,
) : AbstractCoreAppException("Server error (serverCode=$serverCode, httpCode=$httpCode): $backendMessage", cause) {

    override fun getLocalizedErrorMessage(stringProvider: CoreStringProvider): String {
        return stringProvider.backendErrorMessage(serverCode, httpCode, backendMessage)
    }

}
