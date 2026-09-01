package com.oleshchuk.teamties.glue.signup

import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.data.AccountsDataRepository
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.domain.repositories.CreateAccountRepository
import com.oleshchuk.teamties.glue.signup.mappers.MappedNewAccount
import javax.inject.Inject

internal class SignUpCreateAccountRepository @Inject constructor(
    private val accountsDataRepository: AccountsDataRepository,
) : CreateAccountRepository {

    override suspend fun createAccount(account: NewAccount) {
        accountsDataRepository
            .createAccount(MappedNewAccount(account))
            .unwrap()
    }

}
