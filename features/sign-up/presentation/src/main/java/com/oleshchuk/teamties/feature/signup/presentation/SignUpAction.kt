package com.oleshchuk.teamties.feature.signup.presentation

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount

/**
 * Actions processed by SignUpViewModel.
 */
sealed interface SignUpAction {

    /**
     * Create a new user [account].
     */
    data class SignUp(
        val account: NewAccount
    ) : SignUpAction

    /**
     * Execute field validation for the specified [account].
     */
    data class Validate(
        val account: NewAccount
    ) : SignUpAction

    /**
     * Hide errors for the input [field].
     */
    data class ClearError(
        val field: InputField<*>,
    ) : SignUpAction

    /**
     * Enable displaying validation errors for the [field].
     */
    data class EnableErrorMessages(
        val field: InputField<*>,
    ) : SignUpAction

}
