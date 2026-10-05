package com.oleshchuk.teamties.integration.config

data class AppConfig(
    val port: Int,
    val jira: JiraConfig,
    val matrix: MatrixConfig,
    val polling: PollingConfig = PollingConfig(intervalSeconds = 60, linksFile = "data/task-room-links.json"),
    val directoryFile: String = "",
) {
    companion object {
        fun from(env: Map<String, String> = System.getenv()): AppConfig = AppConfig(
            port = env["PORT"]?.toIntOrNull() ?: 8080,
            jira = JiraConfig(
                baseUrl = env["JIRA_BASE_URL"].orBlank().trimEnd('/'),
                email = env["JIRA_EMAIL"].orBlank(),
                token = env["JIRA_TOKEN"].orBlank(),
                projectKey = env["JIRA_PROJECT_KEY"].orBlank(),
            ),
            matrix = MatrixConfig(
                baseUrl = env["MATRIX_BASE_URL"].orBlank().ifBlank { "http://localhost:8008" }.trimEnd('/'),
                botUser = env["BOT_USER"].orBlank(),
                botPassword = env["BOT_PASSWORD"].orBlank(),
            ),
            polling = PollingConfig(
                intervalSeconds = env["POLL_INTERVAL_SECONDS"]?.toLongOrNull()?.coerceAtLeast(5) ?: 60,
                linksFile = env["LINKS_FILE"].orBlank().ifBlank { "data/task-room-links.json" },
            ),
            directoryFile = env["DIRECTORY_FILE"].orBlank(),
        )

        private fun String?.orBlank(): String = this?.trim() ?: ""
    }
}

data class JiraConfig(
    val baseUrl: String,
    val email: String,
    val token: String,
    val projectKey: String = "",
) {
    val isConfigured: Boolean
        get() = baseUrl.isNotBlank() && email.isNotBlank() && token.isNotBlank()
}

data class PollingConfig(
    val intervalSeconds: Long,
    val linksFile: String,
)

data class MatrixConfig(
    val baseUrl: String,
    val botUser: String,
    val botPassword: String,
) {
    val isConfigured: Boolean
        get() = baseUrl.isNotBlank() && botUser.isNotBlank() && botPassword.isNotBlank()
}
