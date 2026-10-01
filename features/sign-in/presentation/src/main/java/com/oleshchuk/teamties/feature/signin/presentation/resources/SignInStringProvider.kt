package com.oleshchuk.teamties.feature.signin.presentation.resources

import com.oleshchuk.teamties.feature.signin.domain.entities.InputField

interface SignInStringProvider {
    val invalidCredentialsError: String
    fun fieldName(field: InputField): String
    fun emptyFieldError(field: InputField): String
}
