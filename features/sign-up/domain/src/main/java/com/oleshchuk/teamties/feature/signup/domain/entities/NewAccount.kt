package com.oleshchuk.teamties.feature.signup.domain.entities

import kotlin.String

/**
 * Data required for registering a new account.
 */
interface NewAccount {

    val login: String
    val password: String
    val repeatPassword: String
    val firstName: String
    val lastName: String
    val age: Int

    data class Default(
        override val login: String = "",
        override val password: String = "",
        override val repeatPassword: String = "",
        override val firstName: String = "",
        override val lastName: String = "",
        override val age: Int = EMPTY_AGE,
    ) : NewAccount

    companion object {
        const val EMPTY_AGE = -1
    }
}

/**
 * Convert all properties from [NewAccount] into a list of fields that
 * can be validated or used for easier rendering.
 */
fun NewAccount.toFieldValues(): List<InputFieldValue<*>> {
    return listOf(
        InputFieldValue(InputField.Login, login),
        InputFieldValue(InputField.Password, password),
        InputFieldValue(InputField.RepeatPassword, repeatPassword),
        InputFieldValue(InputField.FirstName, firstName),
        InputFieldValue(InputField.LastName, lastName),
        InputFieldValue(InputField.Age, age),
    )
}
