package com.oleshchuk.teamties.glue.directory.mappers

import com.oleshchuk.teamties.data.directory.exceptions.DirectoryUnavailableDataException
import com.oleshchuk.teamties.feature.directory.domain.exceptions.DirectoryUnavailableException
import com.oleshchuk.teamties.glue.rethrowMapped

internal inline fun <T> mapDirectoryErrors(block: () -> T): T {
    return rethrowMapped<DirectoryUnavailableDataException, T>({ DirectoryUnavailableException(it) }, block)
}
