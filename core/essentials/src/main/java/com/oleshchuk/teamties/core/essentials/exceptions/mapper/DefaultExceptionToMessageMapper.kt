package com.oleshchuk.teamties.core.essentials.exceptions.mapper

import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider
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
        return if (exception is WithLocalizedMessage) {
            exception.getLocalizedErrorMessage(stringProviderStore)
        } else {
            stringProviderStore<CoreStringProvider>().unknownErrorMessage
        }
    }

}
