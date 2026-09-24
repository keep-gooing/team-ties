package com.oleshchuk.teamties.core.data.network.clients

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import kotlin.time.Duration

internal fun createDefaultOkHttpClient(
    timeout: Duration,
    interceptors: Iterable<Interceptor>
): OkHttpClient {
    return OkHttpClient.Builder()
        .callTimeout(timeout)
        .apply {
            interceptors.forEach(::addInterceptor)
        }
        .build()
}
