package com.oleshchuk.teamties.glue.directory

import android.content.Context
import com.oleshchuk.teamties.feature.directory.presentation.R as DirectoryR
import com.oleshchuk.teamties.feature.directory.domain.resources.DirectoryStringProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class DirectoryStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : DirectoryStringProvider {
    override val directoryUnavailableErrorMessage: String = context.getString(DirectoryR.string.directory_error_unavailable)
}
