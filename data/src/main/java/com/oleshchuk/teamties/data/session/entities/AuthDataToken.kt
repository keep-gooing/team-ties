package com.oleshchuk.teamties.data.session.entities

/**
 * Auth token of the current user session.
 */
sealed class AuthDataToken {

    /**
     * Token does not exist (e.g. user is not logged-in, or the previous
     * token has been expired).
     */
    data object Empty : AuthDataToken()

    /**
     * The user is logged-in and the corresponding [accessToken] exists.
     */
    data class Default(
        val accessToken: String
    ) : AuthDataToken()

}
