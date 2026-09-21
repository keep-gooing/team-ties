package com.oleshchuk.teamties.core.essentials.exceptions.mapper

import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider
import java.io.IOException
import java.net.ConnectException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

/**
 * Default implementation of [ExceptionToMessageMapper] that gets localized
 * messages by using [StringProviderStore]. A localized message is extracted
 * from the exception itself, if it implements [WithLocalizedMessage] marker
 * interface. Otherwise, a default 'Unknown error' message is returned.
 */
class DefaultExceptionToMessageMapper @Inject constructor(
    private val stringProviderStore: StringProviderStore,
) : ExceptionToMessageMapper {

    override fun getLocalizedMessage(exception: Exception): String {
        if (isConnectionException(exception)) {
            if (isLocalHostException(exception)) {
                return stringProviderStore<CoreStringProvider>().localServiceUnavailableMessage
            }
            return stringProviderStore<CoreStringProvider>().connectionErrorMessage
        }
        return if (exception is WithLocalizedMessage) {
            exception.getLocalizedErrorMessage(stringProviderStore)
        } else {
            stringProviderStore<CoreStringProvider>().unknownErrorMessage
        }
    }

    private fun isLocalHostException(exception: Throwable?): Boolean {
        if (exception == null) return false
        val message = exception.message ?: ""
        if (message.contains("10.0.2.2")) return true
        return isLocalHostException(exception.cause)
    }

    private fun isConnectionException(exception: Throwable?): Boolean {
        if (exception == null) return false
        return if (exception is ConnectException || exception is SocketException || exception is SocketTimeoutException || exception is UnknownHostException || exception is IOException) {
            true
        } else {
            isConnectionException(exception.cause)
        }
    }

}
