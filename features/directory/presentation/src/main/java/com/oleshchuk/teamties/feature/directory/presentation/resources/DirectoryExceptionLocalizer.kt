package com.oleshchuk.teamties.feature.directory.presentation.resources

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.directory.domain.exceptions.DirectoryUnavailableException
import javax.inject.Inject

internal class DirectoryExceptionLocalizer @Inject constructor(
    private val stringProvider: DirectoryStringProvider,
) : ExceptionLocalizer {

    override fun localize(exception: Exception): String? = when (exception) {
        is DirectoryUnavailableException -> stringProvider.directoryUnavailableErrorMessage
        else -> null
    }

}
