package com.oleshchuk.teamties.data.directory.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.WithLocalizedMessage
import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore
import com.oleshchuk.teamties.feature.directory.domain.resources.DirectoryStringProvider

/** Thrown when the integration service cannot serve directory data. */
class DirectoryUnavailableDataException(
    message: String = "Failed to load the employee directory",
    cause: Throwable? = null,
) : RuntimeException(message, cause), WithLocalizedMessage {

    override fun getLocalizedErrorMessage(stringProviderStore: StringProviderStore): String {
        return stringProviderStore<DirectoryStringProvider>().directoryUnavailableErrorMessage
    }

}
