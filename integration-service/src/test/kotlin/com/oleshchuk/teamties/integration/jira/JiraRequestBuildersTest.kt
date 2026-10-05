package com.oleshchuk.teamties.integration.jira

import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class JiraRequestBuildersTest {

    @Test
    fun `create issue body has project, summary and issue type`() {
        val body = buildCreateIssueBody(projectKey = "PROJ", summary = "Fix bug")

        val fields = body["fields"]!!.jsonObject
        assertEquals("PROJ", fields["project"]!!.jsonObject["key"]!!.jsonPrimitive.content)
        assertEquals("Fix bug", fields["summary"]!!.jsonPrimitive.content)
        assertEquals("Task", fields["issuetype"]!!.jsonObject["name"]!!.jsonPrimitive.content)
        assertFalse(fields.containsKey("description"))
    }

    @Test
    fun `create issue body wraps description in ADF when provided`() {
        val body = buildCreateIssueBody("PROJ", "Title", description = "Some details")

        val description = body["fields"]!!.jsonObject["description"]!!.jsonObject
        assertEquals("doc", description["type"]!!.jsonPrimitive.content)
        val text = description["content"]!!.jsonArray[0].jsonObject["content"]!!
            .jsonArray[0].jsonObject["text"]!!.jsonPrimitive.content
        assertEquals("Some details", text)
    }

    @Test
    fun `blank description is omitted`() {
        val body = buildCreateIssueBody("PROJ", "Title", description = "   ")
        assertFalse(body["fields"]!!.jsonObject.containsKey("description"))
    }

    @Test
    fun `transition body carries the transition id`() {
        val body = buildTransitionBody("31")
        assertEquals("31", body["transition"]!!.jsonObject["id"]!!.jsonPrimitive.content)
    }

    @Test
    fun `custom issue type is honoured`() {
        val body = buildCreateIssueBody("PROJ", "Title", issueType = "Bug")
        val type = body["fields"]!!.jsonObject["issuetype"]!!.jsonObject["name"]!!.jsonPrimitive.content
        assertTrue(type == "Bug")
    }

    @Test
    fun `assignee account id is set when provided`() {
        val body = buildCreateIssueBody("PROJ", "Fix", assigneeAccountId = "acc-1")
        val assignee = body["fields"]!!.jsonObject["assignee"]!!.jsonObject
        assertEquals("acc-1", assignee["accountId"]!!.jsonPrimitive.content)
    }

    @Test
    fun `assignee is omitted when not provided`() {
        val body = buildCreateIssueBody("PROJ", "Fix")
        assertEquals(null, body["fields"]!!.jsonObject["assignee"])
    }

    @Test
    fun `create project body describes a kanban software project led by the user`() {
        val body = buildCreateProjectBody("PROJ", "Corporate Messenger", leadAccountId = "acc-1")
        assertEquals("PROJ", body["key"]!!.jsonPrimitive.content)
        assertEquals("software", body["projectTypeKey"]!!.jsonPrimitive.content)
        assertEquals("acc-1", body["leadAccountId"]!!.jsonPrimitive.content)
        assertTrue(body["projectTemplateKey"]!!.jsonPrimitive.content.contains("kanban"))
    }
}
