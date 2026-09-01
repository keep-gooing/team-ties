package com.oleshchuk.teamties.feature.signin.domain

import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.exceptions.InvalidCredentialsException
import com.oleshchuk.teamties.feature.signin.domain.exceptions.EmptyFieldException

interface SignInUseCase {

    /**
     * Sign-in into the app. If a user provides valid credentials, they
     * are exchanged for a token, and the latter is saved into a local
     * storage for further usage instead of login/password pair.
     *
     * @throws InvalidCredentialsException
     * @throws EmptyFieldException
     */
    suspend operator fun invoke(credentials: Credentials)

}
