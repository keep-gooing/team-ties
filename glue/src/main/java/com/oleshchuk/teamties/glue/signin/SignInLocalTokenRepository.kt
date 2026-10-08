package com.oleshchuk.teamties.glue.signin

import com.oleshchuk.teamties.data.SessionManager
import com.oleshchuk.teamties.data.session.entities.AuthDataToken
import com.oleshchuk.teamties.feature.signin.domain.entities.Token
import com.oleshchuk.teamties.feature.signin.domain.repositories.LocalTokenRepository
import com.oleshchuk.teamties.glue.signin.mappers.MappedToken
import javax.inject.Inject

internal class SignInLocalTokenRepository @Inject constructor(
    private val sessionManager: SessionManager,
) : LocalTokenRepository {

    override suspend fun saveToken(token: Token) {
        (token as? MappedToken)
            ?.origin
            ?.let { sessionManager.saveToken(it) }
    }

    override suspend fun clearToken() {
        sessionManager.saveToken(AuthDataToken.Empty)
    }

}
