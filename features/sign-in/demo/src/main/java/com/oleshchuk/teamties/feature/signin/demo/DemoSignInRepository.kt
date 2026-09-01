package com.oleshchuk.teamties.feature.signin.demo

import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.entities.Token
import com.oleshchuk.teamties.feature.signin.domain.exceptions.InvalidCredentialsException
import com.oleshchuk.teamties.feature.signin.domain.repositories.SignInRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoSignInRepository @Inject constructor() : SignInRepository {

    override suspend fun signIn(credentials: Credentials): Token {
        delay(1000)
        if (credentials.login == "admin" && credentials.password == "123") {
            return FakeToken
        } else {
            throw InvalidCredentialsException()
        }
    }

    private data object FakeToken : Token

}
