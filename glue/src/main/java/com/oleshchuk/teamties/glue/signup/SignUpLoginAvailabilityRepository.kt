package com.oleshchuk.teamties.glue.signup

import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.data.AccountsDataRepository
import com.oleshchuk.teamties.feature.signup.domain.repositories.LoginAvailabilityRepository
import javax.inject.Inject

internal class SignUpLoginAvailabilityRepository @Inject constructor(
    private val accountsDataRepository: AccountsDataRepository,
) : LoginAvailabilityRepository {

    override suspend fun isLoginAvailable(login: String): Boolean {
        return accountsDataRepository
            .isLoginAvailable(login)
            .unwrap()
    }

}
