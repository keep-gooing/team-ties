package com.oleshchuk.teamties.feature.signup.domain.repositories

import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount

/**
 * A repository for registering a new account.
 */
interface CreateAccountRepository {

    /**
     * Create a new account. In case of any failure, the method throws exception.
     */
    suspend fun createAccount(account: NewAccount)

}
