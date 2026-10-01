package com.oleshchuk.teamties.feature.signin.presentation.resources

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.signin.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signin.domain.exceptions.InvalidCredentialsException
import javax.inject.Inject

internal class SignInExceptionLocalizer @Inject constructor(
    private val stringProvider: SignInStringProvider,
) : ExceptionLocalizer {

    override fun localize(exception: Exception): String? = when (exception) {
        is InvalidCredentialsException -> stringProvider.invalidCredentialsError
        is EmptyFieldException -> stringProvider.emptyFieldError(exception.inputField)
        else -> null
    }

}
