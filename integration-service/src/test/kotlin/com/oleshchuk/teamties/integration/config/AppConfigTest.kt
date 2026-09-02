package com.oleshchuk.teamties.integration.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppConfigTest {

    @Test
    fun `parses a fully provided environment`() {
        val config = AppConfig.from(
            mapOf(
                "PORT" to "9090",
                "JIRA_BASE_URL" to "https://acme.atlassian.net/",
                "JIRA_EMAIL" to "olha@acme.com",
                "JIRA_TOKEN" to "secret-token",
                "MATRIX_BASE_URL" to "http://localhost:8008/",
                "BOT_USER" to "collabbot",
                "BOT_PASSWORD" to "password123",
            )
        )

        assertEquals(9090, config.port)
        assertEquals("https://acme.atlassian.net", config.jira.baseUrl) // trailing slash trimmed
        assertEquals("olha@acme.com", config.jira.email)
        assertEquals("http://localhost:8008", config.matrix.baseUrl)
        assertEquals("collabbot", config.matrix.botUser)
        assertTrue(config.jira.isConfigured)
        assertTrue(config.matrix.isConfigured)
    }

    @Test
    fun `applies defaults for missing values`() {
        val config = AppConfig.from(emptyMap())

        assertEquals(8080, config.port)
        assertEquals("http://localhost:8008", config.matrix.baseUrl)
        assertFalse(config.jira.isConfigured)
        assertFalse(config.matrix.isConfigured)
    }

    @Test
    fun `partial jira config is reported as not configured`() {
        val config = AppConfig.from(
            mapOf("JIRA_BASE_URL" to "https://acme.atlassian.net", "JIRA_EMAIL" to "x@y.z")
        )

        assertFalse(config.jira.isConfigured) // token missing
    }

    @Test
    fun `invalid port falls back to default`() {
        val config = AppConfig.from(mapOf("PORT" to "not-a-number"))

        assertEquals(8080, config.port)
    }
}
