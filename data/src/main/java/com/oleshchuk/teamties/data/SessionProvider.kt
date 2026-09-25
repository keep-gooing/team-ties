package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.session.entities.AuthDataToken
import kotlinx.coroutines.flow.Flow

interface SessionProvider {

    fun getToken(): Flow<AuthDataToken>

}
