package com.oleshchuk.teamties.feature.signin.domain.repositories

import com.oleshchuk.teamties.feature.signin.domain.entities.Token

interface LocalTokenRepository {

    /**
     * Save the [token] into local storage for further usage, so the logged-in
     * user will be able to use the app without entering login and password.
     */
    suspend fun saveToken(token: Token)

}
