package com.oleshchuk.teamties.integration.notifications

import kotlin.test.Test
import kotlin.test.assertEquals

class TaskCreatedCardTest {

    @Test
    fun `card lists key title details and link`() {
        val text = formatTaskCreated("PROJ-7", "Fix login", "To Do", "High", "2026-10-20", "https://x/browse/PROJ-7")

        assertEquals("✅ PROJ-7 — Fix login\nTo Do · High · due 2026-10-20\nhttps://x/browse/PROJ-7", text)
    }

    @Test
    fun `card skips missing details`() {
        val text = formatTaskCreated("PROJ-7", "Fix login", "To Do", null, null, "")

        assertEquals("✅ PROJ-7 — Fix login\nTo Do", text)
    }
}
