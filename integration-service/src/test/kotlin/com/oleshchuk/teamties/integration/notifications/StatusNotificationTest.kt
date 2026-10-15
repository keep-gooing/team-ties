package com.oleshchuk.teamties.integration.notifications

import kotlin.test.Test
import kotlin.test.assertEquals

class StatusNotificationTest {

    @Test
    fun `single transition includes key, both statuses and link`() {
        val message = formatStatusTransitions(
            key = "PROJ-1",
            transitions = listOf(StatusTransition("To Do", "In Progress")),
            url = "https://acme.atlassian.net/browse/PROJ-1",
        )

        assertEquals("🔔 PROJ-1: To Do → In Progress\nhttps://acme.atlassian.net/browse/PROJ-1", message)
    }

    @Test
    fun `several transitions are one line each in the given order`() {
        val message = formatStatusTransitions(
            key = "PROJ-1",
            transitions = listOf(StatusTransition("Backlog", "In Progress"), StatusTransition("In Progress", "Done")),
            url = "",
        )

        assertEquals("🔔 PROJ-1: Backlog → In Progress\n🔔 PROJ-1: In Progress → Done", message)
    }

    @Test
    fun `omits the arrow source when the previous status is unknown`() {
        assertEquals("🔔 PROJ-2: Done", formatStatusTransitions("PROJ-2", listOf(StatusTransition("", "Done")), ""))
    }
}
