package com.oleshchuk.teamties.feature.init.domain.repositories

interface AuthRepository {
    suspend fun isAuthorized(): Boolean
}
