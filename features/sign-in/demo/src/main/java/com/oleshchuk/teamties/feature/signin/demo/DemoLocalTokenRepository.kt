package com.oleshchuk.teamties.feature.signin.demo

import com.oleshchuk.teamties.feature.signin.domain.entities.Token
import com.oleshchuk.teamties.feature.signin.domain.repositories.LocalTokenRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoLocalTokenRepository @Inject constructor() : LocalTokenRepository {
    override suspend fun saveToken(token: Token) = Unit
}
