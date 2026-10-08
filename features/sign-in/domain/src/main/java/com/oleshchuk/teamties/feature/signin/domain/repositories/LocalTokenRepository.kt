package com.oleshchuk.teamties.feature.signin.domain.repositories

import com.oleshchuk.teamties.feature.signin.domain.entities.Token

interface LocalTokenRepository {

    suspend fun saveToken(token: Token)

    suspend fun clearToken()

}
