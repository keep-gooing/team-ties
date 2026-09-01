package com.oleshchuk.teamties.core.data.network.interceptors

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * Add Authorization header to each HTTP-request if the user
 * is logged-in (auth token exists in the [tokenProvider]).
 */
internal class AuthInterceptor @Inject constructor(
    private val tokenProvider: AuthTokenProvider,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider.provideToken()
        return if (token != null) {
            val updatedRequest = chain.request()
                .newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
            chain.proceed(updatedRequest)
        } else {
            chain.proceed(chain.request())
        }
    }

}


interface AuthTokenProvider {

    /**
     * Get the current auth token (if it exists) or return `null` otherwise.
     */
    fun provideToken(): String?

}
