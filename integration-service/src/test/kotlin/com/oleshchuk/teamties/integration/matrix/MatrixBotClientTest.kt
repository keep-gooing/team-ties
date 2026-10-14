package com.oleshchuk.teamties.integration.matrix

import com.oleshchuk.teamties.integration.config.MatrixConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MatrixBotClientTest {

    private val config = MatrixConfig("http://localhost:8008", "collabbot", "secret")

    @Test
    fun `canJoin is true for a room the bot already joined`() = runBlocking {
        val bot = bot(joined = listOf(ROOM), invited = emptyList())
        assertTrue(bot.canJoin(ROOM))
    }

    @Test
    fun `canJoin is true for a room the bot is invited to`() = runBlocking {
        val bot = bot(joined = listOf(OTHER_ROOM), invited = listOf(ROOM))
        assertTrue(bot.canJoin(ROOM))
    }

    @Test
    fun `canJoin is false for a room the bot neither joined nor was invited to`() = runBlocking {
        val bot = bot(joined = listOf(OTHER_ROOM), invited = listOf(OTHER_ROOM))
        assertFalse(bot.canJoin(ROOM))
    }

    @Test
    fun `canJoin fails when the homeserver rejects the lookup`() = runBlocking<Unit> {
        val bot = MatrixBotClient(
            jsonClient(MockEngine { request ->
                if (request.url.encodedPath.endsWith("/login")) {
                    respondJson(LOGIN)
                } else {
                    respond("""{"errcode":"M_UNKNOWN_TOKEN"}""", HttpStatusCode.Unauthorized)
                }
            }),
            config,
        )
        assertFailsWith<MatrixException> { bot.canJoin(ROOM) }
    }

    private fun bot(joined: List<String>, invited: List<String>) = MatrixBotClient(
        jsonClient(MockEngine { request ->
            val path = request.url.encodedPath
            when {
                path.endsWith("/login") -> respondJson(LOGIN)
                path.endsWith("/joined_rooms") ->
                    respondJson("""{"joined_rooms":[${joined.joinToString(",") { "\"$it\"" }}]}""")
                path.endsWith("/sync") -> {
                    require(request.url.parameters["timeout"] == "0")
                    require(request.url.parameters["filter"].orEmpty().contains("\"timeline\":{\"limit\":0}"))
                    respondJson("""{"rooms":{"invite":{${invited.joinToString(",") { "\"$it\":{}" }}}}}""")
                }
                else -> error("Unexpected request $path")
            }
        }),
        config,
    )

    private fun jsonClient(engine: MockEngine) = HttpClient(engine) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    private fun io.ktor.client.engine.mock.MockRequestHandleScope.respondJson(json: String) = respond(
        content = json,
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )

    private companion object {
        const val ROOM = "!team:localhost"
        const val OTHER_ROOM = "!other:localhost"
        const val LOGIN = """{"user_id":"@collabbot:localhost","access_token":"t"}"""
    }
}
