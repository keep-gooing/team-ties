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
                "JIRA_PROJECT_KEY" to "PROJ",
                "POLL_INTERVAL_SECONDS" to "30",
                "LINKS_FILE" to "/tmp/links.json",
            )
        )

        assertEquals(9090, config.port)
        assertEquals("https://acme.atlassian.net", config.jira.baseUrl) // trailing slash trimmed
        assertEquals("olha@acme.com", config.jira.email)
        assertEquals("PROJ", config.jira.projectKey)
        assertEquals("http://localhost:8008", config.matrix.baseUrl)
        assertEquals("collabbot", config.matrix.botUser)
        assertEquals(30, config.polling.intervalSeconds)
        assertEquals("/tmp/links.json", config.polling.linksFile)
        assertTrue(config.jira.isConfigured)
        assertTrue(config.matrix.isConfigured)
    }

    @Test
    fun `polling interval has a sane default and lower bound`() {
        assertEquals(60, AppConfig.from(emptyMap()).polling.intervalSeconds)
        // values below the floor are clamped
        assertEquals(5, AppConfig.from(mapOf("POLL_INTERVAL_SECONDS" to "1")).polling.intervalSeconds)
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
