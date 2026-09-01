package com.oleshchuk.teamties.glue.signin

import com.oleshchuk.teamties.core.essentials.container.map
import com.oleshchuk.teamties.core.essentials.container.mapException
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.data.AccountsDataRepository
import com.oleshchuk.teamties.data.accounts.exceptions.InvalidCredentialsDataException
import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.entities.Token
import com.oleshchuk.teamties.feature.signin.domain.exceptions.InvalidCredentialsException
import com.oleshchuk.teamties.feature.signin.domain.repositories.SignInRepository
import com.oleshchuk.teamties.glue.signin.mappers.MappedCredentials
import com.oleshchuk.teamties.glue.signin.mappers.MappedToken
import javax.inject.Inject

internal class SignInFeatureRepository @Inject constructor(
    private val accountsDataRepository: AccountsDataRepository,
) : SignInRepository {

    override suspend fun signIn(credentials: Credentials): Token {
        return accountsDataRepository
            .signIn(MappedCredentials(credentials))
            .map { MappedToken(it) }
            .mapException(InvalidCredentialsDataException::class, ::InvalidCredentialsException)
            .unwrap()
    }

}
