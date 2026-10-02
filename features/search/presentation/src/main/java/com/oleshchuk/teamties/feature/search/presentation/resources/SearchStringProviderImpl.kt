package com.oleshchuk.teamties.feature.search.presentation.resources

import android.content.Context
import com.oleshchuk.teamties.feature.search.presentation.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class SearchStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SearchStringProvider {

    override val searchUnavailableErrorMessage: String
        get() = context.getString(R.string.search_error_unavailable)

}
