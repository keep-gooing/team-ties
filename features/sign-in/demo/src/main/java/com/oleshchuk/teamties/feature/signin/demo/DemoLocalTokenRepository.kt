package com.oleshchuk.teamties.feature.signin.demo

import android.content.Context
import androidx.core.content.edit
import com.oleshchuk.teamties.core.demo.DemoSession
import com.oleshchuk.teamties.feature.signin.domain.entities.Token
import com.oleshchuk.teamties.feature.signin.domain.repositories.LocalTokenRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoLocalTokenRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : LocalTokenRepository {

    override suspend fun saveToken(token: Token) {
        context.getSharedPreferences(DemoSession.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit { putBoolean(DemoSession.KEY_SIGNED_IN, true) }
    }

    override suspend fun clearToken() {
        context.getSharedPreferences(DemoSession.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit { remove(DemoSession.KEY_SIGNED_IN) }
    }

}
