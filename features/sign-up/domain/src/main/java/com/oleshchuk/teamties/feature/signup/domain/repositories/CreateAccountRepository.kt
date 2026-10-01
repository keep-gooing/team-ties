package com.oleshchuk.teamties.feature.signup.domain.repositories

import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount

interface CreateAccountRepository {

    suspend fun createAccount(account: NewAccount)

}
