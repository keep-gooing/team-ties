package com.oleshchuk.teamties.core.data.network.adapter

import com.oleshchuk.teamties.core.essentials.container.Container.Completed
import kotlinx.serialization.json.Json
import okhttp3.Request
import okio.Timeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Map the [originCall] of type `R` into a new [Call]
 * of type `Container.Completed<R>`.
 */
internal class ContainerCall<R : Any>(
    private val originCall: Call<R?>,
    private val params: ContainerCallAdapter.Params,
) : Call<Completed<R>?> {

    override fun execute(): Response<Completed<R>?> {
        error("Sync network calls are not allowed!")
    }

    override fun enqueue(callback: Callback<Completed<R>?>) {
        originCall.enqueue(
            ContainerCallback(
                exceptionMapperCall = this,
                finalCallback = callback,
                params = params,
            )
        )
    }

    override fun clone(): Call<Completed<R>?> {
        return ContainerCall(originCall, params)
    }

    override fun timeout(): Timeout = originCall.timeout()
    override fun request(): Request = originCall.request()
    override fun isCanceled(): Boolean = originCall.isCanceled
    override fun isExecuted(): Boolean = originCall.isExecuted
    override fun cancel() = originCall.cancel()

}
