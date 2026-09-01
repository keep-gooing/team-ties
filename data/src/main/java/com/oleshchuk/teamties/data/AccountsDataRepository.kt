package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.data.accounts.entities.AuthDataCredentials
import com.oleshchuk.teamties.data.accounts.entities.NewDataAccount
import com.oleshchuk.teamties.data.session.entities.AuthDataToken
import com.oleshchuk.teamties.data.accounts.exceptions.InvalidCredentialsDataException
import com.oleshchuk.teamties.data.accounts.exceptions.LoginNotAvailableDataException

interface AccountsDataRepository {

    /**
     * Sign-in with the specified [credentials].
     *
     * Custom exceptions wrapped into [Container]:
     * - [InvalidCredentialsDataException]
     */
    suspend fun signIn(
        credentials: AuthDataCredentials
    ): Container.Completed<AuthDataToken.Default>

    /**
     * Whether the specified [login] is available for registration or not.
     */
    suspend fun isLoginAvailable(
        login: String
    ): Container.Completed<Boolean>

    /**
     * Create a new [account].
     *
     * Custom exceptions wrapped into [Container]:
     * - [LoginNotAvailableDataException]
     */
    suspend fun createAccount(
        account: NewDataAccount,
    ): Container.Completed<Unit>

}
