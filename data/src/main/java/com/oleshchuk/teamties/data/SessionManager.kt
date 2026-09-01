package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.session.entities.AuthDataToken

interface SessionManager : SessionProvider {

    /**
     * Save the [token] into a local storage for further usage.
     *
     * When the token is saved and valid, the user is authorized in the app.
     */
    suspend fun saveToken(token: AuthDataToken)

}
