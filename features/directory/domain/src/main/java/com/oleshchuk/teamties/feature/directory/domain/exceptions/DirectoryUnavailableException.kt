package com.oleshchuk.teamties.feature.directory.domain.exceptions

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

class DirectoryUnavailableException(
    cause: Throwable? = null,
) : AbstractAppException("Employee directory is unavailable", cause)
