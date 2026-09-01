package com.oleshchuk.teamties.feature.init.demo

import com.oleshchuk.teamties.feature.init.domain.repositories.AuthRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoAuthRepository @Inject constructor() : AuthRepository {

    override suspend fun isAuthorized(): Boolean {
        delay(1000)
        return false
    }

}
