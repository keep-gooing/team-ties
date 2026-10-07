package com.oleshchuk.teamties.data.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.oleshchuk.teamties.core.data.network.interceptors.AuthTokenProvider
import com.oleshchuk.teamties.data.SessionManager
import com.oleshchuk.teamties.data.SessionProvider
import com.oleshchuk.teamties.data.session.entities.AuthDataToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class SessionManagerImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SessionProvider, SessionManager, AuthTokenProvider {

    private val tokenLock = Any()

    @Volatile
    private var cachedToken: AuthDataToken? = null

    override fun getToken(): Flow<AuthDataToken> {
        return dataStore.data.map { preferences ->
            preferences[tokenKey]
                ?.let(AuthDataToken::Default)
                ?: AuthDataToken.Empty
        }
    }

    override suspend fun saveToken(token: AuthDataToken) {
        dataStore.edit { preferences ->
            when (token) {
                is AuthDataToken.Default -> preferences[tokenKey] = token.accessToken
                AuthDataToken.Empty -> preferences.remove(tokenKey)
            }
        }
        synchronized(tokenLock) { cachedToken = token }
    }

    override fun provideToken(): String? {
        val token = cachedToken ?: run {
            val loaded = runBlocking { getToken().first() }
            synchronized(tokenLock) { cachedToken ?: loaded.also { cachedToken = it } }
        }
        return (token as? AuthDataToken.Default)?.accessToken
    }

    private companion object {
        val tokenKey = stringPreferencesKey("token")
    }

}
