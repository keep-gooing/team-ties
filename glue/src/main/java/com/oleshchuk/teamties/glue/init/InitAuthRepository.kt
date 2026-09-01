package com.oleshchuk.teamties.glue.init

import com.oleshchuk.teamties.data.SessionProvider
import com.oleshchuk.teamties.data.session.entities.AuthDataToken
import com.oleshchuk.teamties.feature.init.domain.repositories.AuthRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class InitAuthRepository @Inject constructor(
    private val sessionProvider: SessionProvider,
) : AuthRepository {

    override suspend fun isAuthorized(): Boolean {
        return sessionProvider.getToken()
            .map { it !is AuthDataToken.Empty }
            .first()
    }

}
