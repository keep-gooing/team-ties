package com.oleshchuk.teamties.feature.signup.demo

import com.oleshchuk.teamties.core.demo.DemoAccountsStore
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.domain.repositories.CreateAccountRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

internal class DemoCreateAccountRepository @Inject constructor(
    private val accountsStore: DemoAccountsStore,
) : CreateAccountRepository {

    override suspend fun createAccount(account: NewAccount) {
        delay(1000)
        accountsStore.register(account.login, account.password)
    }

}
