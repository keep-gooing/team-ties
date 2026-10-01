package com.oleshchuk.teamties.feature.init.presentation.resources

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.init.domain.exceptions.DeviceIsRootedException
import javax.inject.Inject

internal class InitExceptionLocalizer @Inject constructor(
    private val stringProvider: InitStringProvider,
) : ExceptionLocalizer {

    override fun localize(exception: Exception): String? = when (exception) {
        is DeviceIsRootedException -> stringProvider.deviceIsRootedErrorMessage
        else -> null
    }

}
