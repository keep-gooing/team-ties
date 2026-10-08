package com.oleshchuk.teamties.feature.signin.demo

import com.oleshchuk.teamties.core.demo.DemoAccountsStore
import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.entities.Token
import com.oleshchuk.teamties.feature.signin.domain.exceptions.InvalidCredentialsException
import com.oleshchuk.teamties.feature.signin.domain.repositories.SignInRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoSignInRepository @Inject constructor(
    private val accountsStore: DemoAccountsStore,
) : SignInRepository {

    override suspend fun signIn(credentials: Credentials): Token {
        delay(1000)
        if (accountsStore.matches(credentials.login, credentials.password)) {
            return FakeToken
        } else {
            throw InvalidCredentialsException()
        }
    }

    private data object FakeToken : Token

}
