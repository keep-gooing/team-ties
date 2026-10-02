package com.oleshchuk.teamties.feature.search.presentation.resources

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.search.domain.exceptions.SearchUnavailableException
import javax.inject.Inject

internal class SearchExceptionLocalizer @Inject constructor(
    private val stringProvider: SearchStringProvider,
) : ExceptionLocalizer {

    override fun localize(exception: Exception): String? = when (exception) {
        is SearchUnavailableException -> stringProvider.searchUnavailableErrorMessage
        else -> null
    }

}
