package com.oleshchuk.teamties.core.data.network.adapter

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.Container.Completed
import kotlinx.serialization.json.Json
import retrofit2.Call
import retrofit2.CallAdapter
import java.lang.reflect.Type

/**
 * A call adepter created by [ContainerCallAdapterFactory] for each
 * Retrofit method returning either [Container] or [Container.Completed].
 *
 * @see ContainerCallAdapterFactory
 */
internal class ContainerCallAdapter<R : Any>(
    private val type: Type,
    private val params: Params,
) : CallAdapter<R, Call<Completed<R>?>> {

    override fun responseType(): Type = type

    override fun adapt(call: Call<R?>): Call<Completed<R>?> {
        return ContainerCall(call, params)
    }

    data class Params(
        val json: Json,
        val httpCodeAnnotations: List<MapHttpCodeToException>,
        val serverCodeAnnotations: List<MapServerCodeToException>,
    )

}
