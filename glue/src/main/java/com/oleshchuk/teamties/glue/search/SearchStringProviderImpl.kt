package com.oleshchuk.teamties.glue.search

import android.content.Context
import com.oleshchuk.teamties.feature.search.presentation.R as SearchR
import com.oleshchuk.teamties.feature.search.domain.resources.SearchStringProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class SearchStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SearchStringProvider {
    override val searchUnavailableErrorMessage: String = context.getString(SearchR.string.search_error_unavailable)
}
