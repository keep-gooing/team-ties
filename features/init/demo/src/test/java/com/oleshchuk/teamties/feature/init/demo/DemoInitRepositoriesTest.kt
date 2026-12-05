package com.oleshchuk.teamties.feature.init.demo

import android.content.Context
import android.content.SharedPreferences
import com.oleshchuk.teamties.core.demo.DemoSession
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Period
import java.time.ZonedDateTime
import java.util.Locale

class DemoInitRepositoriesTest {

    private val previousLocale = Locale.getDefault()

    @After
    fun tearDown() {
        Locale.setDefault(previousLocale)
    }

    @Test
    fun `GIVEN saved session flag WHEN checking authorization THEN flag value is returned`() = runTest {
        val preferences = mockk<SharedPreferences> {
            every { getBoolean(DemoSession.KEY_SIGNED_IN, false) } returnsMany listOf(true, false)
        }
        val context = mockk<Context> {
            every { getSharedPreferences(DemoSession.PREFERENCES_NAME, Context.MODE_PRIVATE) } returns preferences
        }
        val repository = DemoAuthRepository(context)

        assertTrue(repository.isAuthorized())
        assertFalse(repository.isAuthorized())
    }

    @Test
    fun `GIVEN english locale WHEN display time saved THEN feature carries it`() = runTest {
        Locale.setDefault(Locale.ENGLISH)
        val repository = DemoKeyFeaturesRepository()
        val features = repository.getKeyFeatures()
        val time = ZonedDateTime.parse("2026-12-01T10:00:00Z")

        repository.saveDisplayTime(features[1], time)
        val updated = repository.getKeyFeatures()

        assertEquals(3, features.size)
        assertNotEquals(features[1], updated[1])
        assertEquals(features[0], updated[0])
        assertEquals(Period.ofDays(30), repository.getDisplayPeriod())
    }

    @Test
    fun `GIVEN ukrainian locale WHEN features loaded THEN ukrainian texts are returned`() = runTest {
        val repository = DemoKeyFeaturesRepository()
        Locale.setDefault(Locale.ENGLISH)
        val english = repository.getKeyFeatures()
        Locale.setDefault(Locale.forLanguageTag("uk"))
        val ukrainian = repository.getKeyFeatures()

        assertEquals(english.map { it.id }, ukrainian.map { it.id })
        assertNotEquals(english.map { it.title }, ukrainian.map { it.title })
    }

}
