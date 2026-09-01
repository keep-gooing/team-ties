package com.oleshchuk.teamties.feature.signup.domain.repositories

/**
 * A repository for checking whether the specified user login is available or not.
 */
interface LoginAvailabilityRepository {

    suspend fun isLoginAvailable(login: String): Boolean

}
