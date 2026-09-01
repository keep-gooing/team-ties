package com.oleshchuk.teamties.feature.signin.domain.entities

import com.oleshchuk.teamties.feature.signin.domain.resources.SignInStringProvider

/**
 * The enumeration of all input fields within the sign-in feature.
 */
enum class InputField(val fieldName: SignInStringProvider.() -> String) {
    Login(fieldName = { loginFieldName }),
    Password(fieldName = { passwordFieldName }),
}