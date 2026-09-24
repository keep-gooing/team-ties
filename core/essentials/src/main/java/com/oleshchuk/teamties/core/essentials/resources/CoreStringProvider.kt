package com.oleshchuk.teamties.core.essentials.resources

import com.oleshchuk.teamties.core.essentials.entities.HttpCode
import com.oleshchuk.teamties.core.essentials.entities.ServerCode

interface CoreStringProvider : StringProvider {
    val connectionErrorMessage: String
    val unknownErrorMessage: String
    val localServiceUnavailableMessage: String
    val invalidBackendResponseErrorMessage: String
    val tooManyRequests: String
    val deleteAction: String
    val cancelAction: String
    fun backendErrorMessage(
        serverCode: ServerCode,
        httpCode: HttpCode,
        backendMessage: String,
    ): String
}
