package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.session.entities.AuthDataToken
import kotlinx.coroutines.flow.Flow

/**
 * Provider of the current user session represented by [AuthDataToken].
 */
interface SessionProvider {

    /**
     * Listen for the most actual auth token.
     * @return A flow instance that automatically emits auth updates (e.g. after sign-in/sign-out)
     */
    fun getToken(): Flow<AuthDataToken>

}
