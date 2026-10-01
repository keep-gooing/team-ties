package com.oleshchuk.teamties.feature.signin.domain

import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.exceptions.InvalidCredentialsException
import com.oleshchuk.teamties.feature.signin.domain.exceptions.EmptyFieldException

interface SignInUseCase {

    suspend operator fun invoke(credentials: Credentials)

}
