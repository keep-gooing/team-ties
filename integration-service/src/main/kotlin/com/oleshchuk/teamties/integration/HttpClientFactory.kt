package com.oleshchuk.teamties.integration

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Shared outbound HTTP client (Jira + Matrix), JSON-configured and lenient. */
fun createHttpClient(): HttpClient = HttpClient(CIO) {
    expectSuccess = false
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
                // Serialize default values (e.g. Matrix `type` / `m.id.user`
                // discriminators) so request bodies are well-formed.
                encodeDefaults = true
            }
        )
    }
}
