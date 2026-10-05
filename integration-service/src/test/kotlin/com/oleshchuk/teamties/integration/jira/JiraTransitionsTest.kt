package com.oleshchuk.teamties.integration.jira

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JiraTransitionsTest {

    private fun transition(id: String, to: String, category: String) =
        JiraTransitionDto(id = id, name = to, to = JiraStatusDto(name = to, statusCategory = JiraStatusCategoryDto(category)))

    private val kanban = listOf(
        transition("11", "Backlog", "new"),
        transition("21", "Selected for Development", "new"),
        transition("31", "In Progress", "indeterminate"),
        transition("41", "Done", "done"),
    )

    @Test
    fun `exact status name wins`() {
        assertEquals("31", selectTransition(kanban, "in progress")?.id)
    }

    @Test
    fun `missing To Do falls back to the first to-do category status`() {
        assertEquals("11", selectTransition(kanban, "To Do")?.id)
    }

    @Test
    fun `done matches by name`() {
        assertEquals("41", selectTransition(kanban, "Done")?.id)
    }

    @Test
    fun `unknown target without matching name returns null`() {
        assertNull(selectTransition(kanban, "Blocked"))
    }
}
