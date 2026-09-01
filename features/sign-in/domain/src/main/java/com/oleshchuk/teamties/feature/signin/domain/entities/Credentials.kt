package com.oleshchuk.teamties.feature.signin.domain.entities

import com.oleshchuk.teamties.feature.signin.domain.exceptions.EmptyFieldException

/**
 * Credentials used for retrieving an auth token.
 */
interface Credentials {

    val login: String
    val password: String

    data class Default(
        override val login: String,
        override val password: String,
    ) : Credentials

}

/**
 * Validate the [Credentials] instance provided by a user.
 *
 * @throws EmptyFieldException
 */
internal fun Credentials.validate() {
    if (login.isBlank()) throw EmptyFieldException(InputField.Login)
    if (password.isBlank()) throw EmptyFieldException(InputField.Password)
}
