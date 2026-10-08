package com.oleshchuk.teamties.feature.signup.demo

import com.oleshchuk.teamties.core.demo.DemoAccountsStore
import com.oleshchuk.teamties.feature.signup.domain.repositories.LoginAvailabilityRepository
import javax.inject.Inject

internal class DemoLoginAvailabilityRepository @Inject constructor(
    private val accountsStore: DemoAccountsStore,
) : LoginAvailabilityRepository {

    override suspend fun isLoginAvailable(login: String): Boolean {
        return !accountsStore.isLoginTaken(login)
    }

}
