package com.oleshchuk.teamties.feature.signin.domain.resources

import com.oleshchuk.teamties.core.essentials.resources.StringProvider
import com.oleshchuk.teamties.feature.signin.domain.entities.InputField

interface SignInStringProvider : StringProvider {
    val loginFieldName: String
    val passwordFieldName: String
    val invalidCredentialsError: String
    fun emptyFieldError(field: InputField): String
}
