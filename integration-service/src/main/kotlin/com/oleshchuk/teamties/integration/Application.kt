package com.oleshchuk.teamties.integration

import com.oleshchuk.teamties.integration.calendar.CalendarRepository
import com.oleshchuk.teamties.integration.config.AppConfig
import com.oleshchuk.teamties.integration.directory.DirectoryRepository
import com.oleshchuk.teamties.integration.jira.IssueNotFoundException
import com.oleshchuk.teamties.integration.jira.JiraClient
import com.oleshchuk.teamties.integration.jira.JiraException
import com.oleshchuk.teamties.integration.links.TaskRoomRepository
import com.oleshchuk.teamties.integration.model.TaskWarnings
import com.oleshchuk.teamties.integration.notifications.formatTaskCreated
import com.oleshchuk.teamties.integration.matrix.MatrixBotClient
import com.oleshchuk.teamties.integration.polling.StatusPoller
import com.oleshchuk.teamties.integration.search.SearchService
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.slf4j.event.Level
import org.slf4j.LoggerFactory
import java.nio.file.Path
import java.time.LocalDate

private val log = LoggerFactory.getLogger("com.oleshchuk.teamties.integration.Application")

fun main() {
    val config = AppConfig.from()
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") {
        module(config)
    }.start(wait = true)
}

fun Application.module(
    config: AppConfig,
    jiraClient: JiraClient = JiraClient(createHttpClient(), config.jira),
    matrixBotClient: MatrixBotClient = MatrixBotClient(createHttpClient(), config.matrix),
    repository: TaskRoomRepository = TaskRoomRepository(Path.of(config.polling.linksFile)),
    directoryRepository: DirectoryRepository = DirectoryRepository(config.directoryFile),
    calendarRepository: CalendarRepository = CalendarRepository(),
    searchService: SearchService = SearchService(jiraClient, matrixBotClient, config),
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
        exception<IssueNotFoundException> { call, cause ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse(cause.message ?: "Not found"))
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

    if (config.matrix.isConfigured) {
        launch {
            runCatching { matrixBotClient.login() }
                .onFailure { log.warn("Matrix bot login failed at startup: {}", it.message) }
        }
        if (config.jira.isConfigured) {
            StatusPoller(
                jiraClient = jiraClient,
                botClient = matrixBotClient,
                repository = repository,
                intervalSeconds = config.polling.intervalSeconds,
            ).start(this)
        }
    } else {
        log.info("Matrix bot not configured — skipping bot login and status polling.")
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
            require(assignee == "me") { "Only assignee=me is supported" }
            call.respond(jiraClient.getMyAssignedTasks())
        }

        post("/api/tasks") {
            val request = call.receive<CreateTaskRequest>()
            require(request.summary.isNotBlank()) { "summary must not be blank" }
            require(request.summary.trim().length <= MAX_SUMMARY_LENGTH) { "summary must not exceed $MAX_SUMMARY_LENGTH characters" }
            request.dueDate?.let { date ->
                require(runCatching { LocalDate.parse(date) }.isSuccess) { "dueDate must be yyyy-MM-dd" }
            }
            val issue = jiraClient.createIssue(
                summary = request.summary.trim(),
                description = request.description?.trim(),
                priority = request.priority,
                dueDate = request.dueDate,
                assignToMe = request.assignToMe,
            )
            val warnings = issue.warnings.toMutableList()
            val targetStatus = request.status?.trim().orEmpty()
            val created = if (targetStatus.isEmpty() || targetStatus.equals(issue.status, ignoreCase = true)) {
                issue
            } else {
                runCatching { jiraClient.transitionIssue(issue.key, targetStatus) }
                    .onFailure {
                        log.warn("Could not move {} to {}: {}", issue.key, targetStatus, it.message)
                        warnings += TaskWarnings.STATUS_NOT_APPLIED
                    }
                    .getOrDefault(issue)
            }
            if (request.roomId.isNotBlank()) {
                val marker = runCatching { jiraClient.getStatusChangelog(created.key).maxOfOrNull { it.id } ?: 0L }
                    .onFailure { log.warn("Changelog for {} unavailable at link time: {}", created.key, it.message) }
                    .getOrNull()
                repository.link(created.key, request.roomId, created.status, marker)
                val synced = config.matrix.isConfigured && runCatching {
                    check(matrixBotClient.canJoin(request.roomId)) { "bot is not invited to ${request.roomId}" }
                    matrixBotClient.joinRoom(request.roomId)
                    matrixBotClient.sendMessage(
                        request.roomId,
                        formatTaskCreated(
                            key = created.key,
                            title = created.title,
                            status = created.status,
                            priority = created.priority,
                            dueDate = created.dueDate,
                            url = created.url,
                        ),
                    )
                }.onFailure { log.warn("Bot could not announce in {}: {}", request.roomId, it.message) }.isSuccess
                if (!synced) warnings += TaskWarnings.CHAT_SYNC_UNAVAILABLE
            }
            val task = created.copy(warnings = warnings.distinct())
            call.respond(HttpStatusCode.Created, task)
        }

        get("/api/tasks/{key}") {
            val key = call.parameters["key"].orEmpty()
            require(key.isNotBlank()) { "task key must not be blank" }
            call.respond(jiraClient.getIssueDetails(key, roomId = repository.find(key)?.roomId))
        }

        post("/api/tasks/{key}/comments") {
            val key = call.parameters["key"].orEmpty()
            require(key.isNotBlank()) { "task key must not be blank" }
            val request = call.receive<CommentRequest>()
            require(request.body.isNotBlank()) { "comment body must not be blank" }
            call.respond(HttpStatusCode.Created, jiraClient.addComment(key, request.body.trim()))
        }

        post("/api/tasks/{key}/transition") {
            val key = call.parameters["key"].orEmpty()
            require(key.isNotBlank()) { "task key must not be blank" }
            val request = call.receive<TransitionRequest>()
            require(request.status.isNotBlank()) { "status must not be blank" }
            call.respond(jiraClient.transitionIssue(key, request.status))
        }

        get("/api/directory") {
            call.respond(directoryRepository.getAll())
        }
        get("/api/directory/{id}") {
            val id = call.parameters["id"].orEmpty()
            val employee = directoryRepository.findById(id)
                ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Employee $id not found"))
            call.respond(employee)
        }

        get("/api/calendar") {
            call.respond(calendarRepository.getCalendar())
        }

        get("/api/search") {
            val query = call.request.queryParameters["q"].orEmpty()
            require(query.isNotBlank()) { "query parameter 'q' must not be blank" }
            call.respond(searchService.search(query))
        }
    }
}

private const val MAX_SUMMARY_LENGTH = 255

@Serializable
data class CreateTaskRequest(
    val roomId: String = "",
    val summary: String,
    val description: String? = null,
    val priority: String? = null,
    val dueDate: String? = null,
    val status: String? = null,
    val assignToMe: Boolean = true,
)

@Serializable
data class CommentRequest(
    val body: String,
)

@Serializable
data class TransitionRequest(
    val status: String,
)

@Serializable
data class HealthResponse(
    val status: String,
    val jiraConfigured: Boolean,
    val matrixConfigured: Boolean,
)

@Serializable
data class ErrorResponse(val error: String)
