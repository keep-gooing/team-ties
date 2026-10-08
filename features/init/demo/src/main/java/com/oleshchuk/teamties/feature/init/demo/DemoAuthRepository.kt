package com.oleshchuk.teamties.feature.init.demo

import android.content.Context
import com.oleshchuk.teamties.core.demo.DemoSession
import com.oleshchuk.teamties.feature.init.domain.repositories.AuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoAuthRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : AuthRepository {

    override suspend fun isAuthorized(): Boolean {
        delay(1000)
        return context.getSharedPreferences(DemoSession.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getBoolean(DemoSession.KEY_SIGNED_IN, false)
    }

}
