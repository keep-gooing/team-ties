package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.session.entities.AuthDataToken

interface SessionManager : SessionProvider {

    suspend fun saveToken(token: AuthDataToken)

}
