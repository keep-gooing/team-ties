package com.oleshchuk.teamties.feature.signup.domain.repositories

interface LoginAvailabilityRepository {

    suspend fun isLoginAvailable(login: String): Boolean

}
