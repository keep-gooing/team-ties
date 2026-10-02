package com.oleshchuk.teamties.feature.search.domain.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

class SearchUnavailableException(
    cause: Throwable? = null,
) : AbstractAppException("Search is unavailable", cause)
