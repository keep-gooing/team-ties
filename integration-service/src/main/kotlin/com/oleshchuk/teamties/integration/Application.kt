package com.oleshchuk.teamties.integration

import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.jira.JiraException
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.slf4j.event.Level
import org.slf4j.LoggerFactory

private val log = LoggerFactory.getLogger("com.oleshchuk.teamties.integration.Application")

fun main() {
    val config = AppConfig.from()
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") {
        module(config)
    }.start(wait = true)
}

/**
 * Wires plugins, dependencies and routes. Accepts ready-made clients so tests
 * can inject mock HTTP engines.
 */
fun Application.module(
    config: AppConfig,
    jiraClient: JiraClient = JiraClient(createHttpClient(), config.jira),
    matrixBotClient: MatrixBotClient = MatrixBotClient(createHttpClient(), config.matrix),
) {
    install(ContentNegotiation) {
        json(Json { prettyPrint = true; ignoreUnknownKeys = true })
    }
    install(CallLogging) {
        level = Level.INFO
    }
    install(StatusPages) {
        exception<IllegalArgumentException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "Bad request"))
        }
        exception<JiraException> { call, cause ->
            log.warn("Jira error", cause)
            call.respond(HttpStatusCode.BadGateway, ErrorResponse(cause.message ?: "Jira error"))
        }
        exception<Throwable> { call, cause ->
            log.error("Unhandled error", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Internal error"))
        }
    }

    // Verify the bot can log in at startup (non-fatal). Phase 1: login only,
    // no automatic publishing yet.
    if (config.matrix.isConfigured) {
        launch {
            runCatching { matrixBotClient.login() }
                .onFailure { log.warn("Matrix bot login failed at startup: {}", it.message) }
        }
    } else {
        log.info("Matrix bot not configured — skipping startup login.")
    }

    routing {
        get("/health") {
            call.respond(
                HealthResponse(
                    status = "ok",
                    jiraConfigured = config.jira.isConfigured,
                    matrixConfigured = config.matrix.isConfigured,
                )
            )
        }

        get("/api/tasks") {
            val assignee = call.request.queryParameters["assignee"] ?: "me"
            require(assignee == "me") { "Only assignee=me is supported in Phase 1" }
            val tasks = jiraClient.getMyAssignedTasks()
            call.respond(tasks)
        }
    }
}

@Serializable
data class HealthResponse(
    val status: String,
    val jiraConfigured: Boolean,
    val matrixConfigured: Boolean,
)

@Serializable
data class ErrorResponse(val error: String)
