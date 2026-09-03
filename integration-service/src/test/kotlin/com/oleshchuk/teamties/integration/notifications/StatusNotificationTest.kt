package com.oleshchuk.teamties.integration.notifications

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StatusNotificationTest {

    @Test
    fun `includes key, status and link`() {
        val message = formatStatusUpdate(
            key = "PROJ-1",
            newStatus = "In Progress",
            url = "https://acme.atlassian.net/browse/PROJ-1",
        )

        assertEquals(
            "🔔 PROJ-1 → In Progress\nhttps://acme.atlassian.net/browse/PROJ-1",
            message,
        )
    }

    @Test
    fun `omits link line when url is blank`() {
        val message = formatStatusUpdate("PROJ-2", "Done", "")
        assertTrue(message.contains("PROJ-2"))
        assertTrue(message.contains("Done"))
        assertEquals("🔔 PROJ-2 → Done", message)
    }
}
