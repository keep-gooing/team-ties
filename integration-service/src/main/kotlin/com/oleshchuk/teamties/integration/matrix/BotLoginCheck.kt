package com.oleshchuk.teamties.integration.matrix

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.createHttpClient
import kotlinx.coroutines.runBlocking

/**
 * Standalone check that the Matrix bot can log in, runnable on its own:
 *
 * ```
 * MATRIX_BASE_URL=http://localhost:8008 BOT_USER=collabbot BOT_PASSWORD=password123 \
 *   ./gradlew -q runBotLoginCheck
 * ```
 *
 * Prints the resulting user id on success; exits non-zero on failure.
 */
fun main() {
    val config = AppConfig.from()
    if (!config.matrix.isConfigured) {
        System.err.println("Matrix not configured. Set MATRIX_BASE_URL, BOT_USER, BOT_PASSWORD.")
        kotlin.system.exitProcess(2)
    }
    val client = createHttpClient()
    try {
        val userId = runBlocking { MatrixBotClient(client, config.matrix).login() }
        println("Bot login OK: $userId")
    } catch (e: Exception) {
        System.err.println("Bot login FAILED: ${e.message}")
        kotlin.system.exitProcess(1)
    } finally {
        client.close()
    }
}
