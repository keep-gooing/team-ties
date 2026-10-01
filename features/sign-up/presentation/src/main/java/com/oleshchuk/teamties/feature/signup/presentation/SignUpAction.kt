package com.oleshchuk.teamties.feature.signup.presentation

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount

sealed interface SignUpAction {

    data class SignUp(
        val account: NewAccount
    ) : SignUpAction

    data class Validate(
        val account: NewAccount
    ) : SignUpAction

    data class ClearError(
        val field: InputField<*>,
    ) : SignUpAction

    data class EnableErrorMessages(
        val field: InputField<*>,
    ) : SignUpAction

}
