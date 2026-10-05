package com.oleshchuk.teamties.integration.jira

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.createHttpClient
import kotlinx.coroutines.runBlocking
import kotlin.system.exitProcess

fun main() {
    val config = AppConfig.from()
    if (!config.jira.isConfigured || config.jira.projectKey.isBlank()) {
        System.err.println("Jira not configured. Fill JIRA_BASE_URL, JIRA_EMAIL, JIRA_TOKEN, JIRA_PROJECT_KEY in scripts/.env.")
        exitProcess(2)
    }
    val projectKey = config.jira.projectKey
    val client = createHttpClient()
    try {
        runBlocking {
            val jira = JiraClient(client, config.jira)

            val accountId = jira.currentAccountId()
            println("Credentials OK (account $accountId) at ${config.jira.baseUrl}")

            if (jira.projectExists(projectKey)) {
                println("Project $projectKey exists")
            } else {
                jira.createProject(projectKey, name = "Corporate Messenger")
                println("Project $projectKey created (Kanban: To Do -> In Progress -> Done)")
            }

            val myTasks = jira.getMyAssignedTasks()
            if (myTasks.isNotEmpty()) {
                println("${myTasks.size} task(s) already assigned to you — no demo issues added")
            } else {
                DemoIssues.forEach { summary ->
                    val task = jira.createIssue(summary)
                    println("Created ${task.key}: ${task.title} [${task.status}]")
                }
            }
        }
        println("Jira is ready. Restart the integration service to pick it up.")
    } catch (e: Exception) {
        System.err.println("Jira setup FAILED: ${e.message}")
        exitProcess(1)
    } finally {
        client.close()
    }
}

private val DemoIssues = listOf(
    "Prepare the sprint demo of the corporate messenger",
    "Review the integration service API contract",
    "Update the onboarding guide for new employees",
)
