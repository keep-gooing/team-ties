package com.oleshchuk.teamties.feature.signup.presentation.resources

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException
import javax.inject.Inject

internal class SignUpExceptionLocalizer @Inject constructor(
    private val stringProvider: SignUpStringProvider,
) : ExceptionLocalizer {

    override fun localize(exception: Exception): String? = when (exception) {
        is AbstractValidationException -> stringProvider.validationError(exception)
        else -> null
    }

}
