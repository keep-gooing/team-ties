package com.oleshchuk.teamties.core.data.network.adapter

import com.oleshchuk.teamties.core.essentials.container.Container
import kotlinx.serialization.json.Json
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Retrofit
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

/**
 * A custom Call Adapter Factory allowing to return [Container] and
 * [Container.Completed] responses from retrofit interfaces. Also,
 * this factory automatically maps retrofit and serialization exceptions
 * into in-app exceptions:
 * - `HttpException` is mapped to `BackendException`
 * - `IOException` is mapped to `ConnectionException`
 * - `SerializationException` is mapped to `InvalidBackendResponseException`
 * - Other exceptions are mapped to `UnknownException`
 * - Retrofit methods annotated with [MapHttpCodeToException] can additionally
 *   map `HttpException` -> `BackendException` -> any your custom exception.
 */
internal class ContainerCallAdapterFactory(
    private val json: Json,
) : CallAdapter.Factory() {

    override fun get(
        returnType: Type,
        annotations: Array<out Annotation?>,
        retrofit: Retrofit
    ): CallAdapter<*, *>? {
        val expectedCallClass = getRawType(returnType)
        if (expectedCallClass == Call::class.java) {
            val expectedContainerType = getParameterUpperBound(0, returnType as ParameterizedType)
            val expectedContainerClass = getRawType(expectedContainerType)
            if (Container::class.java.isAssignableFrom(expectedContainerClass)) {
                val finalReturnType = getParameterUpperBound(0, expectedContainerType as ParameterizedType)
                return ContainerCallAdapter<Any>(
                    type = finalReturnType,
                    params = ContainerCallAdapter.Params(
                        json = json,
                        httpCodeAnnotations = annotations.filterIsInstance<MapHttpCodeToException>(),
                        serverCodeAnnotations = annotations.filterIsInstance<MapServerCodeToException>(),
                    ),
                )
            }
        }
        return null
    }
}
