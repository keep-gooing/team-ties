package com.oleshchuk.teamties.data.accounts

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.catch
import com.oleshchuk.teamties.core.essentials.container.getOrNull
import com.oleshchuk.teamties.core.essentials.container.map
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.data.AccountsDataRepository
import com.oleshchuk.teamties.data.accounts.entities.AuthDataCredentials
import com.oleshchuk.teamties.data.accounts.entities.NewDataAccount
import com.oleshchuk.teamties.data.accounts.exceptions.LoginNotAvailableDataException
import com.oleshchuk.teamties.data.accounts.remote.AccountsApi
import com.oleshchuk.teamties.data.accounts.remote.dto.CreateAccountRequestDto
import com.oleshchuk.teamties.data.accounts.remote.dto.SetDisplayNameRequestDto
import com.oleshchuk.teamties.data.accounts.remote.dto.SignInRequestDto
import com.oleshchuk.teamties.data.session.entities.AuthDataToken
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AccountsDataRepositoryImpl @Inject constructor(
    private val accountsApi: AccountsApi,
) : AccountsDataRepository {

    override suspend fun signIn(
        credentials: AuthDataCredentials
    ): Container.Completed<AuthDataToken.Default> {
        val request = SignInRequestDto(
            user = credentials.login,
            password = credentials.password,
        )
        return accountsApi.signIn(request)
            .map { AuthDataToken.Default(accessToken = it.accessToken) }
    }

    override suspend fun isLoginAvailable(login: String): Container.Completed<Boolean> {
        return accountsApi
            .isLoginAvailable(login)
            .map { it.available }
            .catch(LoginNotAvailableDataException::class) {
                successContainer(false)
            }
    }

    override suspend fun createAccount(account: NewDataAccount): Container.Completed<Unit> {
        val requestBody = CreateAccountRequestDto(
            username = account.login,
            password = account.password,
        )
        val container = accountsApi.createAccount(requestBody)

        val response = container.getOrNull()
        if (response != null) {
            accountsApi.setDisplayNameAfterSignUp(
                userId = response.userId,
                authHeaderValue = "Bearer ${response.accessToken}",
                body = SetDisplayNameRequestDto(account.displayName)
            )
        }
        return container.map { Unit }
    }

}
