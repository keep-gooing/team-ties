package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.data.accounts.entities.AuthDataCredentials
import com.oleshchuk.teamties.data.accounts.entities.NewDataAccount
import com.oleshchuk.teamties.data.session.entities.AuthDataToken
import com.oleshchuk.teamties.data.accounts.exceptions.InvalidCredentialsDataException
import com.oleshchuk.teamties.data.accounts.exceptions.LoginNotAvailableDataException

interface AccountsDataRepository {

    suspend fun signIn(
        credentials: AuthDataCredentials
    ): Container.Completed<AuthDataToken.Default>

    suspend fun isLoginAvailable(
        login: String
    ): Container.Completed<Boolean>

    suspend fun createAccount(
        account: NewDataAccount,
    ): Container.Completed<Unit>

}
