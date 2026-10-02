package com.oleshchuk.teamties.feature.directory.presentation.resources

import android.content.Context
import com.oleshchuk.teamties.feature.directory.presentation.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class DirectoryStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : DirectoryStringProvider {

    override val directoryUnavailableErrorMessage: String
        get() = context.getString(R.string.directory_error_unavailable)

}
