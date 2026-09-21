package com.oleshchuk.teamties.core.common.android

import android.content.Context
import com.oleshchuk.teamties.core.essentials.entities.HttpCode
import com.oleshchuk.teamties.core.essentials.entities.ServerCode
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * An implementation of [CoreStringProvider] that reads text messages from
 * android string resources.
 */
class CoreStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CoreStringProvider {

    override val connectionErrorMessage = context.getString(R.string.common_connection_error_message)
    override val unknownErrorMessage = context.getString(R.string.common_unknown_error_message)
    override val localServiceUnavailableMessage: String = context.getString(R.string.common_local_service_unavailable)
    override val invalidBackendResponseErrorMessage = context.getString(R.string.common_invalid_response_from_the_remote_server)
    override val tooManyRequests: String = context.getString(R.string.common_too_many_requests)
    override val deleteAction: String = context.getString(R.string.common_delete)
    override val cancelAction: String = context.getString(R.string.common_cancel)

    override fun backendErrorMessage(
        serverCode: ServerCode,
        httpCode: HttpCode,
        backendMessage: String,
    ): String {
        return if (serverCode.value.isNotBlank()) {
            context.getString(R.string.common_backend_server_error_message, serverCode.value, httpCode.value, backendMessage)
        } else {
            context.getString(R.string.common_backend_error_message, httpCode.value, backendMessage)
        }
    }

}
