package com.oleshchuk.teamties.feature.signup.demo

import com.oleshchuk.teamties.feature.signup.domain.repositories.LoginAvailabilityRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

internal class DemoLoginAvailabilityRepository @Inject constructor() : LoginAvailabilityRepository {

    override suspend fun isLoginAvailable(login: String): Boolean {
        return login != "admin"
    }

}
