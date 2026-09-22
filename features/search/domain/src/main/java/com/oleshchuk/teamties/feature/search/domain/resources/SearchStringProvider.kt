package com.oleshchuk.teamties.feature.search.domain.resources

import com.oleshchuk.teamties.core.essentials.resources.StringProvider

interface SearchStringProvider : StringProvider {
    val searchUnavailableErrorMessage: String
}
