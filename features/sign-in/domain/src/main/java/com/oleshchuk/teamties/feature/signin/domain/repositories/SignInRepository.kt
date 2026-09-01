package com.oleshchuk.teamties.feature.signin.domain.repositories

import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.entities.Token
import com.oleshchuk.teamties.feature.signin.domain.exceptions.InvalidCredentialsException

interface SignInRepository {

    /**
     * Exchange the specified [credentials] for a token.
     *
     * @throws InvalidCredentialsException
     */
    suspend fun signIn(credentials: Credentials): Token

}
