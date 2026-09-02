package com.oleshchuk.teamties.integration.config

/**
 * Application configuration, sourced exclusively from environment variables.
 * No secrets are hard-coded — Jira token and bot password come from the
 * environment only (see README).
 */
data class AppConfig(
    val port: Int,
    val jira: JiraConfig,
    val matrix: MatrixConfig,
) {
    companion object {
        /**
         * Builds [AppConfig] from an environment map (defaults to the real
         * process environment). Missing optional values fall back to blanks;
         * [JiraConfig.isConfigured] / [MatrixConfig.isConfigured] report whether
         * the respective integration is usable.
         */
        fun from(env: Map<String, String> = System.getenv()): AppConfig = AppConfig(
            port = env["PORT"]?.toIntOrNull() ?: 8080,
            jira = JiraConfig(
                baseUrl = env["JIRA_BASE_URL"].orBlank().trimEnd('/'),
                email = env["JIRA_EMAIL"].orBlank(),
                token = env["JIRA_TOKEN"].orBlank(),
            ),
            matrix = MatrixConfig(
                baseUrl = env["MATRIX_BASE_URL"].orBlank().ifBlank { "http://localhost:8008" }.trimEnd('/'),
                botUser = env["BOT_USER"].orBlank(),
                botPassword = env["BOT_PASSWORD"].orBlank(),
            ),
        )

        private fun String?.orBlank(): String = this?.trim() ?: ""
    }
}

data class JiraConfig(
    val baseUrl: String,
    val email: String,
    val token: String,
) {
    val isConfigured: Boolean
        get() = baseUrl.isNotBlank() && email.isNotBlank() && token.isNotBlank()
}

data class MatrixConfig(
    val baseUrl: String,
    val botUser: String,
    val botPassword: String,
) {
    val isConfigured: Boolean
        get() = baseUrl.isNotBlank() && botUser.isNotBlank() && botPassword.isNotBlank()
}
