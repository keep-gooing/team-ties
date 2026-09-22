package com.oleshchuk.teamties.feature.directory.domain.resources

import com.oleshchuk.teamties.core.essentials.resources.StringProvider

interface DirectoryStringProvider : StringProvider {
    val directoryUnavailableErrorMessage: String
}
