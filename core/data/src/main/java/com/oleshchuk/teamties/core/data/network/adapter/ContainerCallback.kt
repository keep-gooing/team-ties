package com.oleshchuk.teamties.core.data.network.adapter

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.Container.Completed
import com.oleshchuk.teamties.core.essentials.container.errorContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.data.network.dto.ErrorDto
import com.oleshchuk.teamties.core.essentials.entities.HttpCode
import com.oleshchuk.teamties.core.essentials.entities.ServerCode
import com.oleshchuk.teamties.core.essentials.exceptions.BackendException
import com.oleshchuk.teamties.core.essentials.exceptions.ConnectionException
import com.oleshchuk.teamties.core.essentials.exceptions.InvalidBackendResponseException
import com.oleshchuk.teamties.core.essentials.exceptions.RateLimitException
import com.oleshchuk.teamties.core.essentials.exceptions.UnknownException
import com.oleshchuk.teamties.core.essentials.logger.Logger
import kotlinx.serialization.json.Json
import okio.IOException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.reflect.KClass

/**
 * A retrofit call [Callback] accepting an origin response
 * of type [R] and wrapping it into a response of [Container.Completed], along
 * with exception mapping. See [ContainerCallAdapter] for more details.
 */
internal class ContainerCallback<R : Any>(
    private val exceptionMapperCall: ContainerCall<R>,
    private val finalCallback: Callback<Completed<R>?>,
    params: ContainerCallAdapter.Params,
) : Callback<R?> {

    private val json: Json = params.json
    private val httpCodeAnnotations: List<MapHttpCodeToException> = params.httpCodeAnnotations
    private val serverCodeAnnotations: List<MapServerCodeToException> = params.serverCodeAnnotations

    override fun onResponse(call: Call<R?>, response: Response<R?>) {
        val container: Completed<R>? = if (response.isSuccessful) {
            response.body()?.let { successContainer(it) }
        } else {
            val mappedException = response.toMappedException()
            errorContainer(mappedException)
        }
        val response = Response.success(container)
        finalCallback.onResponse(exceptionMapperCall, response)
    }

    override fun onFailure(call: Call<R?>, t: Throwable) {
        val mappedException = if (t is IOException) {
            ConnectionException(t)
        } else {
            UnknownException(t)
        }
        val container: Completed<R> = errorContainer(mappedException)
        finalCallback.onResponse(
            exceptionMapperCall,
            Response.success(container)
        )
    }

    private fun Response<R?>.toMappedException(): Exception {
        return try {
            val httpCode = HttpCode(code())
            val errorBody = errorBody()?.string()
                ?.let { json.decodeFromString<ErrorDto>(it) }
            val serverCode = errorBody
                ?.errcode
                ?.let(::ServerCode)
                ?: ServerCode("")
            val backendMessage = errorBody
                ?.error
                ?: message()

            val backendException = BackendException(httpCode, serverCode, backendMessage)
            wrapBackendException(backendException)
        } catch (e: Exception) {
            InvalidBackendResponseException(e)
        }
    }

    private fun wrapBackendException(backendException: BackendException): Exception {
        return try {
            val serverCode = backendException.serverCode
            val httpCode = backendException.httpCode

            if (backendException.isRateLimitError()) {
                return RateLimitException(backendException)
            }

            serverCodeAnnotations
                .firstOrNull { it.serverCode == serverCode.value }
                ?.kClass
                ?.createException(backendException)
                ?: httpCodeAnnotations
                .firstOrNull { it.httpCode == httpCode.value }
                ?.kClass
                ?.createException(backendException)
                ?: backendException
        } catch (e: Exception) {
            Logger.e(e, "Failed to map BackendException")
            backendException
        }
    }

    private fun KClass<*>.createException(
        backendException: BackendException
    ): Exception {
        return this.java
            .getDeclaredConstructor(Throwable::class.java)
            .newInstance(backendException) as Exception
    }

    private fun BackendException.isRateLimitError() = httpCode.value == 429

}
