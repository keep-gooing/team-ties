package com.oleshchuk.teamties.integration.matrix

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.createHttpClient
import kotlinx.coroutines.runBlocking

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
