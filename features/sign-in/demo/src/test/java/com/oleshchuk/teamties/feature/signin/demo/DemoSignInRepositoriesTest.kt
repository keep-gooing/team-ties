package com.oleshchuk.teamties.feature.signin.demo

import android.content.Context
import android.content.SharedPreferences
import com.oleshchuk.teamties.core.demo.DemoAccountsStore
import com.oleshchuk.teamties.core.demo.DemoSession
import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.exceptions.InvalidCredentialsException
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoSignInRepositoriesTest {

    @Test
    fun `GIVEN default account WHEN signing in THEN token is returned only for matching password`() = runTest {
        val store = DemoAccountsStore()
        val repository = DemoSignInRepository(store)

        assertNotNull(repository.signIn(Credentials.Default(" Admin ", "123 ")))
        val error = runCatching { repository.signIn(Credentials.Default("admin", "wrong")) }.exceptionOrNull()
        assertTrue(error is InvalidCredentialsException)
        store.register("new", "pass")
        assertNotNull(repository.signIn(Credentials.Default("NEW", "pass")))
    }

    @Test
    fun `GIVEN token repository WHEN saving and clearing THEN session flag is updated`() = runTest {
        val editor = mockk<SharedPreferences.Editor>(relaxed = true)
        val preferences = mockk<SharedPreferences> { every { edit() } returns editor }
        val context = mockk<Context> {
            every { getSharedPreferences(DemoSession.PREFERENCES_NAME, Context.MODE_PRIVATE) } returns preferences
        }
        val repository = DemoLocalTokenRepository(context)

        repository.saveToken(mockk())
        repository.clearToken()

        verify { editor.putBoolean(DemoSession.KEY_SIGNED_IN, true) }
        verify { editor.remove(DemoSession.KEY_SIGNED_IN) }
        verify(exactly = 2) { editor.apply() }
    }

}
