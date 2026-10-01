package com.oleshchuk.teamties.feature.init.domain.exceptions.base

import com.oleshchuk.teamties.core.essentials.exceptions.base.AbstractAppException

abstract class AbstractInitAppException(
    message: String,
    cause: Throwable? = null,
) : AbstractAppException(message, cause)
