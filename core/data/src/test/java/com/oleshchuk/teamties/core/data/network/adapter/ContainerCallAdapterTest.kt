package com.oleshchuk.teamties.core.data.network.adapter

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.exceptions.BackendException
import com.oleshchuk.teamties.core.essentials.exceptions.ConnectionException
import com.oleshchuk.teamties.core.essentials.exceptions.InvalidBackendResponseException
import com.oleshchuk.teamties.core.essentials.exceptions.RateLimitException
import com.oleshchuk.teamties.core.essentials.exceptions.UnknownException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Timeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

class ContainerCallAdapterTest {

    class NotFoundException(cause: Throwable) : Exception(cause)

    class ForbiddenException(cause: Throwable) : Exception(cause)

    class BrokenException : Exception()

    private interface Service {
        fun container(): Call<Container<String>>
        fun plain(): Call<String>
        fun other(): List<String>
    }

    private val json = Json { ignoreUnknownKeys = true }
    private val retrofit = Retrofit.Builder().baseUrl("http://localhost/").build()
    private val factory = ContainerCallAdapterFactory(json)

    private fun returnType(name: String) = Service::class.java.getDeclaredMethod(name).genericReturnType

    private fun params(
        http: List<MapHttpCodeToException> = emptyList(),
        server: List<MapServerCodeToException> = emptyList(),
    ) = ContainerCallAdapter.Params(json, http, server)

    private class FakeCall(
        private val response: Response<String?>? = null,
        private val failure: Throwable? = null,
    ) : Call<String?> {
        var canceled = false

        override fun enqueue(callback: Callback<String?>) {
            if (failure != null) callback.onFailure(this, failure) else callback.onResponse(this, response!!)
        }

        override fun execute(): Response<String?> = response!!
        override fun isExecuted() = true
        override fun cancel() {
            canceled = true
        }
        override fun isCanceled() = canceled
        override fun clone(): Call<String?> = this
        override fun request(): Request = Request.Builder().url("http://localhost/x").build()
        override fun timeout(): Timeout = Timeout.NONE
    }

    private fun run(origin: FakeCall, params: ContainerCallAdapter.Params = params()): Container.Completed<String>? {
        var result: Container.Completed<String>? = null
        val call = ContainerCallAdapter<String>(String::class.java, params).adapt(origin)
        call.enqueue(object : Callback<Container.Completed<String>?> {
            override fun onResponse(call: Call<Container.Completed<String>?>, response: Response<Container.Completed<String>?>) {
                result = response.body()
            }

            override fun onFailure(call: Call<Container.Completed<String>?>, t: Throwable) = Unit
        })
        return result
    }

    private fun error(code: Int, body: String) = FakeCall(Response.error(code, body.toResponseBody(null)))

    private fun exceptionOf(container: Container.Completed<String>?): Exception =
        (container as Container.Error).exception

    @Test
    fun `GIVEN call returning container WHEN factory asked THEN adapter is created only for container calls`() {
        val adapter = factory.get(returnType("container"), arrayOf(MapHttpCodeToException(404, NotFoundException::class)), retrofit)

        assertNotNull(adapter)
        assertEquals(String::class.java, adapter!!.responseType())
        assertNull(factory.get(returnType("plain"), emptyArray(), retrofit))
        assertNull(factory.get(returnType("other"), emptyArray(), retrofit))
    }

    @Test
    fun `GIVEN successful response WHEN enqueued THEN success container is delivered`() {
        assertEquals("ok", (run(FakeCall(Response.success("ok"))) as Container.Success).value)
        assertNull(run(FakeCall(Response.success(null))))
    }

    @Test
    fun `GIVEN transport failures WHEN enqueued THEN they are mapped to app exceptions`() {
        assertTrue(exceptionOf(run(FakeCall(failure = IOException()))) is ConnectionException)
        assertTrue(exceptionOf(run(FakeCall(failure = SerializationException("bad")))) is InvalidBackendResponseException)
        assertTrue(exceptionOf(run(FakeCall(failure = IllegalStateException()))) is UnknownException)
    }

    @Test
    fun `GIVEN error responses WHEN enqueued THEN codes are mapped through annotations`() {
        val params = params(
            http = listOf(MapHttpCodeToException(404, NotFoundException::class), MapHttpCodeToException(500, BrokenException::class)),
            server = listOf(MapServerCodeToException("M_FORBIDDEN", ForbiddenException::class)),
        )

        assertTrue(exceptionOf(run(error(403, """{"errcode":"M_FORBIDDEN","error":"no"}"""), params)) is ForbiddenException)
        assertTrue(exceptionOf(run(error(404, """{"errcode":"M_NOT_FOUND","error":"missing"}"""), params)) is NotFoundException)
        assertTrue(exceptionOf(run(error(429, EMPTY_ERROR), params)) is RateLimitException)
        assertTrue(exceptionOf(run(error(500, EMPTY_ERROR), params)) is BackendException)
        val plain = exceptionOf(run(error(400, """{"errcode":null,"error":"Bad input"}"""), params)) as BackendException
        assertEquals("Bad input", plain.backendMessage)
        assertTrue(exceptionOf(run(error(400, "not json"), params)) is InvalidBackendResponseException)
        assertTrue(exceptionOf(run(error(400, "{}"), params)) is InvalidBackendResponseException)
    }

    @Test
    fun `GIVEN container call WHEN delegating methods used THEN origin call is used`() {
        val origin = FakeCall(Response.success("ok"))
        val call = ContainerCall(origin, params())

        assertEquals(origin.request().url, call.request().url)
        assertSame(Timeout.NONE, call.timeout())
        assertTrue(call.isExecuted)
        assertFalse(call.isCanceled)
        call.cancel()
        assertTrue(call.isCanceled)
        assertNotNull(call.clone())
        assertTrue(runCatching { call.execute() }.isFailure)
    }

    private companion object {
        const val EMPTY_ERROR = """{"errcode":null,"error":null}"""
    }

}
